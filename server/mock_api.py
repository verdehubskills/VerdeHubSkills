# -*- coding: utf-8 -*-
"""Mock API VerdeHubSkills — Python, biblioteca padrão (sem dependências externas).
Uso: python server/mock_api.py  (sobe em http://localhost:8080 e serve o front em /)
Implementa os 5 endpoints do contrato + POSTs de demonstração:
- GET /actuator/health
- GET /api/talentos/{id}
- GET /api/desafios
- GET /api/vagas
- GET /api/ranking?vaga={id}
- POST /api/submissoes
- POST /api/recrutamento/solicitar-entrevista
"""
import json
import datetime
import pathlib
import urllib.parse
import re
import unicodedata
import os
import secrets
import time
import urllib.request
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
import auth_mock

ROOT = pathlib.Path(__file__).resolve().parent.parent
DATA = json.loads((ROOT / "data" / "seed.json").read_text(encoding="utf-8"))
TALENTOS = DATA["talentos"]
DESAFIOS = DATA["desafios"]
TRILHAS = DATA["trilhas"]
VAGAS = DATA["vagas"]
ENTREVISTAS = list(DATA.get("entrevistas", []))
# Próximo código anônimo para talento que se cadastra pelo site (nunca o nome).
PROXIMO_CODIGO = [max((t["id"] for t in TALENTOS), default=0) + 1]
CODIGOS_EMAIL = {}
SOLICITACOES_CODIGO_EMAIL = {}
ULTIMA_SOLICITACAO_CODIGO_EMAIL = {}
MOSTRAR_CODIGO_DEMO = os.environ.get("VERDEHUB_MOCK_SHOW_CODES", "").lower() == "true"

# XP e competência comprovada (ADR 0005): o XP só sobe por entrega APROVADA.
# Guarda só o que muda em relação ao seed, por talento_id.
PERFIS = {}        # talento_id -> {"xp": int, "competencias": [...], "trilhas": [ids], "curriculo": {}}
SUBMISSOES = []    # {id, talento_id, desafio_id, url, resumo, status, xp_creditado, data}


# Candidaturas (talento -> vaga): é o que a triagem do recrutador vê e o que o talento acompanha.
CANDIDATURAS = []
PROXIMA_CANDIDATURA = [1]
SOLICITACOES = {}   # (talento_id, vaga_id) -> True quando o recrutador pediu entrevista
AGENDAMENTOS = {}   # (talento_id, vaga_id) -> data/hora ISO da entrevista marcada


def entrevista_solicitada(talento_id, vaga_id):
    return bool(SOLICITACOES.get((talento_id, vaga_id)))


def solicitar_codigo_email(email, user_id, finalidade):
    destinatario = str(email or "").strip().lower()
    agora = time.time()
    solicitacoes = [quando for quando in SOLICITACOES_CODIGO_EMAIL.get(destinatario, [])
                    if agora - quando < 3600]
    if agora - ULTIMA_SOLICITACAO_CODIGO_EMAIL.get((destinatario, finalidade), 0) < 60:
        return {"erro": "Aguarde 60 segundos antes de solicitar outro código."}, 429
    if len(solicitacoes) >= 5:
        return {"erro": "Limite de códigos por e-mail atingido. Tente novamente mais tarde."}, 429

    codigo = f"{secrets.randbelow(1_000_000):06d}"
    CODIGOS_EMAIL[(destinatario, finalidade)] = {
        "hash": auth_mock.bcrypt_hash(codigo),
        "user_id": user_id,
        "expira": agora + 600,
        "tentativas": 0,
        "consumido": False
    }
    solicitacoes.append(agora)
    SOLICITACOES_CODIGO_EMAIL[destinatario] = solicitacoes
    ULTIMA_SOLICITACAO_CODIGO_EMAIL[(destinatario, finalidade)] = agora
    resposta = {"mensagem": "Se o e-mail puder receber o código, você receberá uma mensagem válida por 10 minutos."}
    if MOSTRAR_CODIGO_DEMO:
        resposta["codigoDemo"] = codigo
    return resposta, 200


def consumir_codigo_email(email, user_id, finalidade, codigo):
    destinatario = str(email or "").strip().lower()
    registro = CODIGOS_EMAIL.get((destinatario, finalidade))
    if (not registro or registro["consumido"] or registro["expira"] <= time.time()
            or registro["user_id"] != user_id or registro["tentativas"] >= 5):
        return False
    if not auth_mock.senha_confere(str(codigo or ""), registro["hash"]):
        registro["tentativas"] += 1
        if registro["tentativas"] >= 5:
            registro["consumido"] = True
        return False
    registro["consumido"] = True
    return True


def agendamento_de(talento_id, vaga_id):
    return AGENDAMENTOS.get((talento_id, vaga_id))


def eliminado(talento_id):
    """Talento eliminado definitivamente pelo admin: não volta em ranking nem em listas."""
    try:
        return talento_id in DELETADOS
    except NameError:
        return False


def conta_de(talento_id):
    """True quando o id pertence a uma conta de verdade (cadastrada pelo site)."""
    return any(u.get("talento_id") == talento_id for u in auth_mock.USUARIOS)


def recrutador_tem_candidatura(quem, talento_id):
    """Recrutador só revisa evidências de quem se candidatou a uma vaga da própria empresa."""
    for candidatura in CANDIDATURAS:
        if candidatura.get("talento_id") != talento_id:
            continue
        vaga = next((v for v in VAGAS if v.get("id") == candidatura.get("vaga_id")), None)
        if vaga and auth_mock.pode_ver_vaga(quem, vaga):
            return True
    return False


def perfil_de(talento_id):
    """Perfil do talento: começa no seed (se houver) e recebe o que foi conquistado aqui.

    Conta de verdade NUNCA herda nada do seed de demonstração: se o id colidir com um
    talento fictício, o perfil começa zerado (0 XP, nenhuma competência).
    """
    base = None if conta_de(talento_id) else next((t for t in TALENTOS if t["id"] == talento_id), None)
    extra = PERFIS.setdefault(talento_id, {})
    usuario = next((u for u in auth_mock.USUARIOS if u.get("talento_id") == talento_id), None)
    competencias = list(extra.get("competencias") or (base or {}).get("competencias") or [])
    trilhas = list(extra.get("trilhas") or (base or {}).get("trilhasIds") or [])
    xp = extra.get("xp", (base or {}).get("xp", 0))
    return {
        "id": talento_id,
        "codigo": (base or {}).get("codigo") or (usuario or {}).get("codigo") or
                  (("TALENTO-#%03d" % talento_id) if talento_id else ""),
        "nome": (base or {}).get("nome") or (usuario or {}).get("nome") or "",
        "municipio": (base or {}).get("municipio") or (usuario or {}).get("municipio") or "",
        "xp": xp,
        "nivel": max(1, xp // 100 + 1),
        "competencias": [c for c in competencias if c.get("validada", True)],
        "trilhasConcluidas": len(trilhas),
        "trilhasIds": trilhas,
        "desafiosEntregues": len([x for x in SUBMISSOES if x["talento_id"] == talento_id]),
        "desafiosAprovados": len([x for x in SUBMISSOES if x["talento_id"] == talento_id and x["status"] == "APROVADO"]),
        "curriculo": extra.get("curriculo") or {},
        "novo": base is None,
    }



# ---------------------------------------------------------
# Perfil completo do talento (dados pessoais) e moderação
# ---------------------------------------------------------
CAMPOS_PERFIL = ["cep", "logradouro", "numero", "complemento", "bairro", "estado", "telefone",
                 "dataNascimento", "genero", "disponibilidade", "areaProfissional", "fotoUrl"]
LIMITES = {"cep": 9, "logradouro": 120, "numero": 20, "complemento": 120, "bairro": 80, "estado": 2,
           "telefone": 40, "dataNascimento": 10, "genero": 20, "disponibilidade": 60,
           "areaProfissional": 80, "fotoUrl": 900000}


def perfil_completo(talento_id):
    base = {} if conta_de(talento_id) else (next((t for t in TALENTOS if t["id"] == talento_id), None) or {})
    extra = PERFIS.get(talento_id, {})
    dados = dict(base)
    dados.update(extra.get("dados") or {})
    usuario = next((u for u in auth_mock.USUARIOS if u.get("talento_id") == talento_id), None) or {}
    cur = extra.get("curriculo") or {}
    preenchidos = sum(1 for k in ("tituloProfissional", "resumo", "experiencias", "formacao") if (cur.get(k) or "").strip())
    return {
        "id": talento_id,
        "codigoAnonimo": dados.get("codigo") or usuario.get("codigo") or
                         (("TALENTO-#%03d" % talento_id) if talento_id else ""),
        "nome": dados.get("nome") or usuario.get("nome") or "",
        "email": dados.get("email") or usuario.get("email") or "",
        "cep": dados.get("cep") or "",
        "logradouro": dados.get("logradouro") or "",
        "numero": dados.get("numero") or "",
        "complemento": dados.get("complemento") or "",
        "bairro": dados.get("bairro") or "",
        "municipio": dados.get("municipio") or "",
        "estado": dados.get("estado") or "RS",
        "telefone": dados.get("telefone") or "",
        "dataNascimento": dados.get("dataNascimento") or "",
        "genero": dados.get("genero") or "",
        "disponibilidade": dados.get("disponibilidade") or "",
        "areaProfissional": dados.get("areaProfissional") or "",
        "fotoUrl": dados.get("fotoUrl") or "",
        "xp": extra.get("xp", dados.get("xp", 0)),
        "percentualCurriculo": round(preenchidos * 100 / 4),
        "curriculo": cur,
        "competencias": [c for c in (extra.get("competencias") or dados.get("competencias") or []) if c.get("validada", True)],
        "trilhasConcluidas": extra.get("trilhas") or dados.get("trilhasIds") or [],
        "desafiosEntregues": len([x for x in SUBMISSOES if x["talento_id"] == talento_id]),
        "desafiosAprovados": len([x for x in SUBMISSOES if x["talento_id"] == talento_id and x["status"] == "APROVADO"]),
        "statusModeracao": extra.get("statusModeracao") or "PENDENTE",
        "motivoModeracao": extra.get("motivoModeracao") or "",
    }


# Candidaturas reais: talento -> vaga (a triagem do recrutador lê daqui).
# O seed já registra uma entrevista para o TALENTO-#042 na vaga 10; manter a
# candidatura correspondente deixa a demonstração coerente no painel do recrutador/admin.
CANDIDATURAS = []
for entrevista in ENTREVISTAS:
    try:
        vaga_id = int(entrevista.get("vagaId"))
    except (TypeError, ValueError):
        continue
    talento = next((t for t in TALENTOS if t.get("codigo") == entrevista.get("codigo")), None)
    if talento is None:
        continue
    talento_id = int(talento["id"])
    CANDIDATURAS.append({
        "id": len(CANDIDATURAS) + 1,
        "talento_id": talento_id,
        "vaga_id": vaga_id,
        "status": "EM_ANALISE",
        "data": "",
    })
    SOLICITACOES[(talento_id, vaga_id)] = True
PROXIMA_CANDIDATURA = [len(CANDIDATURAS) + 1]

# Talentos eliminados de vez: o perfil não pode ser recriado pela visualização do admin.
DELETADOS = set()


def salvar_foto(talento_id, valor):
    """Foto enviada pelo talento: grava o arquivo em uploads/ e devolve a URL servida."""
    if not valor:
        return ""
    if not valor.startswith("data:image/"):
        return valor[:300]
    import base64
    cabecalho, _, dados = valor.partition(",")
    ext = "png" if "png" in cabecalho else "webp" if "webp" in cabecalho else "jpg"
    pasta = ROOT / "uploads"
    pasta.mkdir(exist_ok=True)
    nome = f"talento-{talento_id}.{ext}"
    try:
        (pasta / nome).write_bytes(base64.b64decode(dados))
    except Exception:
        return ""
    return "/api/fotos/" + nome


MINIMO_IDADE = 16

def empresa_para_recrutador_id(empresa):
    """No mock de demonstração, vagas do seed pertencem ao recrutador demo.

    O ID precisa coincidir com auth_mock.USUARIOS: recrutador de demonstração usa
    recrutador_id=1. Usar outro ID fazia o front ocultar todas as candidaturas.
    """
    return 1


for _vaga_seed in VAGAS:
    _vaga_seed.setdefault("recrutadorId", empresa_para_recrutador_id(_vaga_seed.get("empresa")))


def validar_nascimento(data_nascimento):
    """Só entra quem tem 16 anos ou mais (quem completa 16 hoje pode). Devolve (ok, mensagem)."""
    texto = (data_nascimento or "").strip()
    if not texto:
        return True, None
    try:
        nascimento = datetime.date.fromisoformat(texto)
    except ValueError:
        return False, "Data de nascimento inválida: use o formato AAAA-MM-DD."
    hoje = datetime.date.today()
    limite = hoje.replace(year=hoje.year - MINIMO_IDADE) if (hoje.month, hoje.day) != (2, 29) \
        else datetime.date(hoje.year - MINIMO_IDADE, 2, 28)
    if nascimento > limite:
        return False, "É preciso ter 16 anos ou mais (quem completa 16 anos hoje já pode)."
    if nascimento < hoje.replace(year=hoje.year - 120):
        return False, "Data de nascimento inválida."
    return True, None


def salvar_perfil(talento_id, body):
    p = PERFIS.setdefault(talento_id, {})
    dados = dict(p.get("dados") or {})
    if body.get("nome"):
        dados["nome"] = body["nome"].strip()[:150]
    if body.get("email"):
        dados["email"] = body["email"].strip()[:150]
    # A conta manda: e-mail e nome de exibição saem do usuário, não de um perfil paralelo.
    usuario = next((u for u in auth_mock.USUARIOS if u.get("talento_id") == talento_id), None) or {}
    if usuario.get("email"):
        dados["email"] = usuario["email"]
    if body.get("municipio"):
        dados["municipio"] = body["municipio"].strip()[:100]
    for campo in CAMPOS_PERFIL:
        if campo in body:
            if campo == "fotoUrl":
                dados[campo] = salvar_foto(talento_id, body.get(campo) or "")
            else:
                dados[campo] = (body.get(campo) or "").strip()[:LIMITES[campo]]
    p["dados"] = dados
    cur = dict(p.get("curriculo") or {})
    for campo in ("tituloProfissional", "resumo", "experiencias", "formacao"):
        if campo in body:
            cur[campo] = (body.get(campo) or "").strip()[:2000]
    p["curriculo"] = cur
    # Editar o próprio perfil não derruba a aprovação: quem decide moderação é o admin.
    return perfil_completo(talento_id)

def creditar_xp(submissao, proficiencia=None):
    """Credita o XP de uma entrega APROVADA, uma única vez, e grava a competência."""
    if submissao.get("xp_creditado"):
        return 0, None
    desafio = next((d for d in DESAFIOS if str(d.get("id")) == str(submissao["desafio_id"])), None)
    if not desafio:
        return 0, None
    tid = submissao["talento_id"]
    p = PERFIS.setdefault(tid, {})
    atual = perfil_de(tid)
    ganho = int(desafio.get("xpRecompensa") or 0)
    p["xp"] = atual["xp"] + ganho
    comps = list(p.get("competencias") or atual["competencias"])
    trilha = next((t for t in TRILHAS if str(t.get("id")) == str(desafio.get("trilhaId"))), None)
    nome_comp = (trilha or {}).get("competencia") or desafio.get("categoria") or "Prática"
    nota = proficiencia if proficiencia is not None else 80
    nota = max(0, min(100, int(nota)))
    existente = next((c for c in comps if c["nome"].lower() == str(nome_comp).lower()), None)
    if existente:
        existente["proficiencia"] = max(existente.get("proficiencia", 0), nota)
    else:
        comps.append({"nome": nome_comp, "proficiencia": nota, "validada": True})
    p["competencias"] = comps
    trilha_id = desafio.get("trilhaId")
    if trilha_id:
        trilhas = list(p.get("trilhas") or atual["trilhasIds"])
        if trilha_id not in trilhas:
            trilhas.append(trilha_id)
        p["trilhas"] = trilhas
    submissao["xp_creditado"] = True
    return ganho, nome_comp


def calcular_match(talento):
    """Skill Match: média das proficiências validadas (0 se não houver nenhuma)."""
    comps = [c for c in talento.get("competencias", []) if c.get("validada", True)]
    return round(sum(c["proficiencia"] for c in comps) / len(comps), 1) if comps else 0.0


def requisitos_vaga(vaga):
    """[(competência, peso)] da vaga. Vem do seed; sem requisitos, usa as competências pedidas."""
    req = vaga.get("requisitos") or []
    if req and isinstance(req[0], dict):
        return [(r.get("nome") or r.get("competencia"), float(r.get("peso") or 1)) for r in req]
    if req:
        return [(r[0], float(r[1] if len(r) > 1 else 1)) for r in req]
    return [(c, 1.0) for c in (vaga.get("competencias") or [])]


def aderencia_vaga(talento, vaga):
    """Aderência = proficiência nas competências que a vaga pede (mesma fórmula do front)."""
    comps = {c["nome"]: c.get("proficiencia", 0) for c in talento.get("competencias", []) if c.get("validada", True)}
    req = requisitos_vaga(vaga)
    soma = pesos = 0.0
    for nome, peso in req:
        soma += comps.get(nome, 0) * peso
        pesos += peso
    cobertura = (soma / pesos) if pesos else 0.0
    feitas = [t for t in (talento.get("trilhasIds") or []) if t in (vaga.get("trilhasRelacionadas") or [])]
    total = len(vaga.get("trilhasRelacionadas") or []) or 1
    bonus_trilhas = (len(feitas) / total) * 15
    mesmo_municipio = (talento.get("municipio") or "").lower() == (vaga.get("municipio") or "").lower() and bool(talento.get("municipio"))
    mesmo_estado = (talento.get("estado") or "RS") == (vaga.get("estado") or "RS")
    bonus_local = 3 if mesmo_municipio else (2 if mesmo_estado else (1 if vaga.get("modalidade") == "remoto" else 0))
    score = round(calcular_match(talento) * 0.55 + cobertura * 0.30 + bonus_trilhas + bonus_local, 1)
    return min(99.0, score)


def avaliacao_ia(talento, vaga):
    """Leitura da IA para a triagem: pontos fortes, pontos fracos e recomendação.

    Não decide nada: quem chama para a entrevista é o recrutador. Sem competência
    validada a IA NÃO inventa critério — diz que não há evidência.
    """
    comps = {c["nome"]: c.get("proficiencia", 0) for c in talento.get("competencias", []) if c.get("validada", True)}
    req = requisitos_vaga(vaga)
    if not comps:
        return {
            "fonte": "sem-evidencia",
            "resumo": "Sem competência validada ainda: não há entrega aprovada neste perfil.",
            "fortes": [], "fracos": [n for n, _ in req][:3],
            "recomendacao": "Não recomendado para entrevista neste momento",
            "score": 0,
        }
    fortes, fracos = [], []
    for nome, _peso in req:
        nota = comps.get(nome, 0)
        if nota >= 70:
            fortes.append(f"{nome} ({nota}/100)")
        elif nota == 0:
            fracos.append(f"{nome}: sem evidência")
        else:
            fracos.append(f"{nome} ({nota}/100)")
    for nome, nota in comps.items():
        if nome not in [n for n, _ in req] and nota >= 70:
            fortes.append(f"{nome} validada fora do que a vaga pede ({nota}/100)")
    ader = aderencia_vaga(talento, vaga)
    if ader >= 60 and len(fortes) >= 2:
        rec = "Recomendado para entrevista"
    elif ader >= 35 or fortes:
        rec = "Entrevista possível: pontos a validar com perguntas técnicas"
    else:
        rec = "Não recomendado para entrevista neste momento"
    return {
        "fonte": "criterios",
        "resumo": f"Aderência {str(ader).replace('.', ',')}% com {len(fortes)} ponto(s) forte(s) nas competências da vaga.",
        "fortes": fortes[:4], "fracos": fracos[:4], "recomendacao": rec, "score": ader,
    }



CRITERIOS_IA = {
    101: ["consumo", "kwh", "solar", "economia", "melhoria"],
    102: ["impacto", "indicador", "ação", "prazo", "responsável"],
    103: ["indicador", "gráfico", "média", "conclusão", "painel"],
}

def analisar_entrega_ia(desafio_id, resumo, url):
    texto = unicodedata.normalize("NFD", (resumo or "").lower()).encode("ascii", "ignore").decode()
    criterios = CRITERIOS_IA.get(desafio_id, ["indicador", "ação", "resultado", "prazo"])
    atendidos = [c for c in criterios if unicodedata.normalize("NFD", c).encode("ascii", "ignore").decode() in texto]
    tem_numero = bool(re.search(r"\d", texto))
    tem_link = bool(re.match(r"https?://.+\..+", url or ""))
    score = round(len(atendidos) / len(criterios) * 60)
    score += 15 if len(texto) >= 120 else 8 if len(texto) >= 60 else 0
    score += 15 if tem_numero else 0
    score += 10 if tem_link else 0
    score = min(100, score)
    faltando = [c for c in criterios if c not in atendidos]
    # Sem IA, estrutura com palavra-chave não recomenda aprovação: critério
    # obrigatório faltando limita a nota e quem decide é o mentor.
    if faltando:
        score = min(score, 74)
    if len(atendidos) * 2 < len(criterios):
        score = min(score, 49)
    return {
        "score": score,
        "veredito": "Recomendado para aprovação" if score >= 75 else "Revisar antes de aprovar" if score >= 50 else "Entrega incompleta",
        "atendidos": atendidos,
        "faltando": faltando,
        "temNumero": tem_numero,
        "temLink": tem_link,
        "feedback": ("Faltou evidenciar: " + ", ".join(faltando) + ".") if faltando else "Todos os critérios do desafio foram evidenciados no resumo.",
        "observacao": "Pré-validação automática pelos critérios do desafio.",
    }



def analisar_link(url, desafio_id):
    """Confere se o link é URL válida e, se for GitHub, se o repositório tem relação com o desafio."""
    if not re.match(r"https?://[^\s]+\.[^\s]+", url or ""):
        return {"valido": False, "relevante": False, "motivo": "Link inválido: cole uma URL completa, por exemplo https://github.com/usuario/repositorio."}
    caminho = re.sub(r"^https?://[^/]+", "", url).strip("/")
    if not caminho:
        return {"valido": True, "relevante": False, "motivo": "Link genérico: cole o endereço direto da entrega (repositório, arquivo ou planilha), não a página inicial do site."}
    if re.match(r"https?://github\.com/[^/]+/?$", url):
        return {"valido": True, "relevante": False, "motivo": "Link do GitHub sem repositório: cole o endereço completo, por exemplo https://github.com/usuario/repositorio."}
    m = re.match(r"https?://github\.com/([^/]+)/([^/#?]+)", url)
    if not m:
        return {"valido": True, "relevante": None, "motivo": "Link válido fora do GitHub; a relevância é conferida na validação."}
    owner, repo = m.group(1), m.group(2).removesuffix(".git")
    texto_repo = repo.lower()
    try:
        req = urllib.request.Request(f"https://api.github.com/repos/{owner}/{repo}",
                                     headers={"Accept": "application/vnd.github+json", "User-Agent": "VerdeHubSkills"})
        with urllib.request.urlopen(req, timeout=10) as resp:
            dados = json.loads(resp.read().decode("utf-8"))
        texto_repo += " " + (dados.get("description") or "").lower()
        req2 = urllib.request.Request(f"https://api.github.com/repos/{owner}/{repo}/readme",
                                      headers={"Accept": "application/vnd.github.raw", "User-Agent": "VerdeHubSkills"})
        with urllib.request.urlopen(req2, timeout=10) as resp:
            texto_repo += " " + resp.read().decode("utf-8", "ignore").lower()[:4000]
    except Exception:
        return {"valido": True, "relevante": False, "motivo": "Repositório do GitHub não encontrado ou inacessível. Confira o link."}
    criterios = CRITERIOS_IA.get(desafio_id, [])
    palavras = criterios + ["verde", "sustent", "esg", "energia", "solar", "impacto", "ambiente", "residuo", "consumo", "indicador"]
    achadas = [p for p in palavras if unicodedata.normalize("NFD", p).encode("ascii","ignore").decode() in unicodedata.normalize("NFD", texto_repo).encode("ascii","ignore").decode()]
    if len(achadas) >= 2:
        return {"valido": True, "relevante": True, "motivo": f"Repositório relacionado ao desafio ({', '.join(achadas[:4])})."}
    return {"valido": True, "relevante": False, "motivo": "O repositório do link não parece relacionado ao tema do desafio. Envie o link da entrega correta."}

def analisar_com_gemini(desafio_id, resumo, url):
    """IA de verdade: chama o Gemini se GEMINI_API_KEY estiver no ambiente. Sem chave ou com erro, retorna None e cai para a regra por critérios."""
    chave = os.environ.get("GEMINI_API_KEY", "").strip()
    if not chave:
        return None
    prompt = (
        f"Você é o validador do VerdeHubSkills. Use linguagem neutra, sem presumir gênero. Analise a entrega do desafio {desafio_id} "
        "pelos critérios deste desafio: " + ", ".join(CRITERIOS_IA.get(desafio_id, ["impacto","indicador","ação","prazo","responsável"])) + ", métrica numérica e link. Não cobre critérios de outros desafios. "
        f"Resumo do talento: {resumo} Link: {url} "
        "Responda SOMENTE JSON válido com score (0-100), veredito "
        "(Recomendado para aprovação | Revisar antes de aprovar | Entrega incompleta), "
        "atendidos (lista), faltando (lista), feedback (até 2 frases em português citando os problemas concretos do texto, como unidades incompatíveis com o indicador, impacto que não é ambiental ou ação que aumenta o impacto; se a entrega estiver boa, cite os pontos fortes)."
    )
    corpo = json.dumps({"contents": [{"parts": [{"text": prompt}]}],
                        "generationConfig": {"responseMimeType": "application/json", "temperature": 0.2}}).encode("utf-8")
    req = urllib.request.Request(
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent",
        data=corpo, headers={"Content-Type": "application/json", "x-goog-api-key": chave})
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            dados = json.loads(resp.read().decode("utf-8"))
        resultado = json.loads(dados["candidates"][0]["content"]["parts"][0]["text"])
        resultado["fonte"] = "Gemini"
        regra = analisar_entrega_ia(desafio_id, resumo, url)
        resultado["atendidos"] = regra["atendidos"]
        resultado["faltando"] = regra["faltando"]
        resultado["temNumero"] = regra["temNumero"]
        resultado["temLink"] = bool(re.match(r"https?://.+\..+", url or ""))
        resultado["observacao"] = "Pré-validação automática pelos critérios do desafio."
        return resultado
    except Exception:
        return None


def chamar_gemini(prompt):
    chave = os.environ.get("GEMINI_API_KEY", "").strip()
    if not chave:
        return None
    corpo = json.dumps({"contents": [{"parts": [{"text": prompt}]}],
                        "generationConfig": {"responseMimeType": "application/json", "temperature": 0.3}}).encode("utf-8")
    req = urllib.request.Request(
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent",
        data=corpo, headers={"Content-Type": "application/json", "x-goog-api-key": chave})
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            dados = json.loads(resp.read().decode("utf-8"))
        return json.loads(dados["candidates"][0]["content"]["parts"][0]["text"])
    except Exception:
        return None

ENTREGAS_ANTERIORES = []
def detectar_copia(resumo):
    palavras = set(re.findall(r"[a-z]{4,}", unicodedata.normalize("NFD", (resumo or "").lower()).encode("ascii","ignore").decode()))
    maior = 0
    for anterior in ENTREGAS_ANTERIORES:
        outras = set(re.findall(r"[a-z]{4,}", unicodedata.normalize("NFD", anterior.lower()).encode("ascii","ignore").decode()))
        if palavras and outras:
            maior = max(maior, len(palavras & outras) / max(1, len(palavras | outras)))
    ENTREGAS_ANTERIORES.append(resumo or "")
    return round(maior * 100)

class VerdeHubHandler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(ROOT / "frontend"), **kwargs)

    def log_message(self, fmt, *args):
        pass

    def _token(self):
        header = self.headers.get("Authorization", "")
        return header[7:].strip() if header.startswith("Bearer ") else None

    def _quem(self):
        return auth_mock.quem_e(self._token())

    def _exigir(self, papeis=None):
        """Devolve a identidade ou já responde 401/403 e retorna None."""
        quem = self._quem()
        if not quem:
            self._send_json({"erro": "Autenticação necessária. Faça login para continuar."}, 401)
            return None
        if papeis and quem["papel"] not in papeis:
            self._send_json({"erro": "Seu perfil não tem permissão para esta ação."}, 403)
            return None
        return quem

    def _exigir_troca_de_senha(self, caminho):
        """Senha temporária: só troca de senha (e /me, /logout) até o usuário trocar."""
        liberadas = ("/api/auth/trocar-senha", "/api/auth/me", "/api/auth/eu", "/api/auth/logout")
        if any(caminho.startswith(x) for x in liberadas):
            return False
        quem = self._quem()
        if not quem or not quem.get("trocarSenha"):
            return False
        self._send_json({"erro": "Troque a senha temporária antes de continuar."}, 403)
        return True

    def _send_json(self, payload, status=200):
        raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Cache-Control", "no-store")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)

    def do_OPTIONS(self):
        self.send_response(204)
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, POST, PATCH, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Content-Type, Authorization")
        self.end_headers()

    def do_PATCH(self):
        length = int(self.headers.get("Content-Length", 0))
        body = json.loads(self.rfile.read(length) or b"{}")
        if self.path == "/api/lgpd/perfil":
            quem = self._exigir([auth_mock.PAPEL_TALENTO])
            if not quem:
                return
            # Regra de idade no servidor: 16 anos ou mais (quem completa hoje pode).
            ok_idade, msg_idade = validar_nascimento(body.get("dataNascimento"))
            if not ok_idade:
                return self._send_json({"erro": msg_idade}, 400)
            auth_mock.auditar(quem["usuarioId"], "ALTERACAO_DADOS", "titular atualizou o perfil")
            return self._send_json(salvar_perfil(quem["talentoId"], body))

        if self.path.startswith("/api/admin/usuarios/") and self.path.endswith("/eliminar"):
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                uid = int(self.path.split("/")[4])
            except (ValueError, IndexError):
                return self._send_json({"erro": "ID inválido"}, 400)
            alvo = auth_mock.usuario_por_id(uid)
            if not alvo:
                return self._send_json({"erro": "Usuário não encontrado."}, 404)
            if alvo["papel"] == auth_mock.PAPEL_ADMIN:
                return self._send_json({"erro": "A conta de administrador não pode ser eliminada."}, 403)
            if not alvo.get("exclusao_solicitada"):
                return self._send_json({"erro": "O titular ainda não pediu a exclusão desta conta."}, 409)
            tid = alvo.get("talento_id")
            auth_mock.auditar(quem["usuarioId"], "ELIMINACAO_DEFINITIVA",
                              "admin concluiu a exclusao do usuario " + str(uid))
            auth_mock.USUARIOS.remove(alvo)
            if tid:
                # Eliminação definitiva: sai o perfil, as trilhas, as competências e as entregas.
                PERFIS.pop(tid, None)
                DELETADOS.add(tid)
                CANDIDATURAS[:] = [c for c in CANDIDATURAS if c.get("talento_id") != tid]
                SUBMISSOES[:] = [x for x in SUBMISSOES if x.get("talento_id") != tid]
                try:
                    CONTATOS_REAIS.pop(tid, None)
                except NameError:
                    pass
            return self._send_json({"sucesso": True, "mensagem": "Conta eliminada definitivamente."})

        if self.path.startswith("/api/moderacao/perfis/"):
            if self.command == "PATCH":
                return self.do_PATCH_moderacao(body)
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                tid = int(self.path.rsplit("/", 1)[-1])
            except ValueError:
                return self._send_json({"erro": "ID inválido"}, 400)
            status = (body.get("status") or "PENDENTE").upper()
            if status not in ("PENDENTE", "APROVADO", "BLOQUEADO"):
                return self._send_json({"erro": "Status inválido."}, 400)
            p = PERFIS.setdefault(tid, {})
            p["statusModeracao"] = status
            p["motivoModeracao"] = (body.get("motivo") or "")[:255]
            auth_mock.auditar(quem["usuarioId"], "MODERACAO_PERFIL", f"talento {tid} -> {status}")
            return self._send_json(perfil_completo(tid))

        if self.path == "/api/lgpd/curriculo":
            quem = self._exigir()
            if not quem:
                return
            if not quem.get("talentoId"):
                return self._send_json({"erro": "Só o talento tem currículo."}, 403)
            perfil = PERFIS.setdefault(quem["talentoId"], {})
            perfil["curriculo"] = {
                "tituloProfissional": (body.get("tituloProfissional") or "").strip()[:150],
                "resumo": (body.get("resumo") or "").strip()[:2000],
                "experiencias": (body.get("experiencias") or "").strip()[:2000],
                "formacao": (body.get("formacao") or "").strip()[:2000],
            }
            auth_mock.auditar(quem["usuarioId"], "ALTERACAO_DADOS", "titular atualizou o curriculo")
            return self._send_json({"sucesso": True, "curriculo": perfil["curriculo"]})
        if self.path.startswith("/api/admin/usuarios/"):
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                uid = int(self.path.rsplit("/", 1)[-1])
            except ValueError:
                return self._send_json({"erro": "ID inválido"}, 400)
            usuario, erro = auth_mock.definir_ativo(uid, body.get("ativo", False), quem)
            if erro:
                return self._send_json(erro[1], erro[0])
            return self._send_json(usuario)
        return self._send_json({"erro": "Endpoint não encontrado"}, 404)

    def do_PATCH_moderacao(self, body):
        quem = self._exigir([auth_mock.PAPEL_ADMIN])
        if not quem:
            return
        try:
            tid = int(self.path.rsplit("/", 1)[-1])
        except ValueError:
            return self._send_json({"erro": "ID inválido"}, 400)
        status = (body.get("status") or "PENDENTE").upper()
        if status not in ("PENDENTE", "APROVADO", "BLOQUEADO"):
            return self._send_json({"erro": "Status inválido."}, 400)
        p = PERFIS.setdefault(tid, {})
        p["statusModeracao"] = status
        p["motivoModeracao"] = (body.get("motivo") or "")[:255]
        auth_mock.auditar(quem["usuarioId"], "MODERACAO_PERFIL", f"talento {tid} -> {status}")
        return self._send_json(perfil_completo(tid))

    def do_DELETE(self):
        length = int(self.headers.get("Content-Length", 0))
        body = json.loads(self.rfile.read(length) or b"{}")
        return self.do_DELETE_simulado(body)

    def do_DELETE_simulado(self, body):
        if self.path in ("/api/lgpd/conta", "/api/lgpd/conta/excluir"):
            if self._exigir_troca_de_senha(self.path):
                return
            quem = self._exigir()
            if not quem:
                return
            usuario = auth_mock.usuario_por_id(quem["usuarioId"])
            if not usuario:
                return self._send_json({"erro": "Usuário não encontrado."}, 404)
            if usuario["papel"] == auth_mock.PAPEL_ADMIN:
                return self._send_json({"erro": "A conta de administrador não pode ser excluída por aqui."}, 403)
            if not auth_mock.senha_confere(body.get("senha") or "", usuario["senha_hash"]):
                return self._send_json({"erro": "Senha incorreta. A exclusão não foi feita."}, 400)
            if not consumir_codigo_email(usuario["email"], usuario["id"], "ACCOUNT_DELETION", body.get("codigo")):
                return self._send_json({"erro": "Código de e-mail inválido ou expirado."}, 400)
            # Eliminação (LGPD art. 18, VI): anonimiza o talento e apaga o login.
            tid = usuario.get("talento_id")
            if tid:
                alvo = next((t for t in TALENTOS if t["id"] == tid), None)
                if alvo:
                    alvo["nome"] = "Talento anonimizado"
                    alvo["email"] = "anonimizado@verdehubskills.invalid"
                    alvo["municipio"] = "Não informado"
                    alvo["ficticio"] = False
                # Fica na lista do admin até ele concluir a eliminação definitiva.
                PERFIS.setdefault(tid, {})["anonimizado"] = True
            auth_mock.auditar(usuario["id"], "EXCLUSAO_CONTA",
                              "titular pediu exclusao; dados pessoais anonimizados e acesso desativado")
            usuario["ativo"] = False
            usuario["exclusao_solicitada"] = True
            usuario["senha_hash"] = ""   # não consegue mais entrar
            return self._send_json({"sucesso": True,
                                    "mensagem": "Seus dados pessoais foram anonimizados e o acesso encerrado. A conta permanece registrada para o administrador concluir a eliminação."})
        return self._send_json({"erro": "Endpoint não encontrado"}, 404)

    def do_GET(self):
        parsed = urllib.parse.urlparse(self.path)

        # Senha temporária: nada além da troca de senha até o usuário trocar.
        if self._exigir_troca_de_senha(parsed.path):
            return

        # Foto de perfil: a imagem guardada é servida como arquivo, não como JSON.
        if parsed.path.startswith("/api/fotos/"):
            arquivo = parsed.path.rsplit("/", 1)[-1]
            caminho = ROOT / "uploads" / arquivo
            if not caminho.exists():
                return self._send_json({"erro": "Sem foto"}, 404)
            mime = "image/png" if arquivo.endswith(".png") else "image/webp" if arquivo.endswith(".webp") else "image/jpeg"
            raw = caminho.read_bytes()
            self.send_response(200)
            self.send_header("Content-Type", mime)
            self.send_header("Cache-Control", "public, max-age=60")
            self.send_header("Content-Length", str(len(raw)))
            self.end_headers()
            return self.wfile.write(raw)

        query = urllib.parse.parse_qs(parsed.query)

        if self.path == "/api/validacao/submissoes":
            quem = self._exigir([auth_mock.PAPEL_ADMIN, auth_mock.PAPEL_RECRUTADOR])
            if not quem:
                return
            desafios = {d["id"]: d for d in DESAFIOS}
            fila = []
            for x in SUBMISSOES:
                if x.get("xp_creditado") or x.get("status") != "PENDENTE":
                    continue
                talent_id = x.get("talento_id")
                if quem["papel"] == auth_mock.PAPEL_RECRUTADOR:
                    if not recrutador_tem_candidatura(quem, talent_id):
                        continue
                d = desafios.get(x.get("desafio_id"), {})
                info = perfil_completo(x.get("talento_id") or 0)
                fila.append({
                    "id": x["id"], "talentoId": x.get("talento_id"),
                    "codigo": info.get("codigoAnonimo") or "",
                    "desafioId": x.get("desafio_id"), "desafio": d.get("titulo", ""),
                    "url": x.get("url"), "resumo": x.get("resumo", ""),
                    "status": x.get("status"), "xp": d.get("xpRecompensa", 0),
                    "notaIA": (x.get("analise_ia") or {}).get("score"),
                    "feedbackIA": (x.get("analise_ia") or {}).get("feedback"),
                    "data": x.get("data", ""),
                })
            return self._send_json(fila)

        if self.path == "/api/validacao/minhas-entregas":
            quem = self._exigir()
            if not quem:
                return
            tid = quem.get("talentoId")
            minhas = [s for s in SUBMISSOES if s.get("talento_id") == tid]
            desafios = {d["id"]: d for d in DESAFIOS}
            return self._send_json([
                {"id": s["id"], "desafioId": s.get("desafio_id"),
                 "desafio": desafios.get(s.get("desafio_id"), {}).get("titulo", ""), "status": s["status"],
                 "url": s.get("url", ""), "resumo": s.get("resumo", ""),
                 "notaIA": (s.get("analise_ia") or {}).get("score"),
                 "feedbackIA": (s.get("analise_ia") or {}).get("feedback"),
                 "xpGanho": desafios.get(s.get("desafio_id"), {}).get("xpRecompensa", 0)
                 if s.get("xp_creditado") else 0, "data": s.get("data") or ""}
                for s in minhas
            ])

        if parsed.path in ("/actuator/health", "/api/health"):
            return self._send_json({"status": "UP"})

        if parsed.path == "/api/auth/eu":
            quem = self._exigir()
            if not quem:
                return
            return self._send_json(quem)

        if parsed.path.startswith("/api/admin/usuarios"):
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            lista = auth_mock.listar_usuarios()
            for u in lista:
                reg = auth_mock.usuario_por_id(u["id"]) or {}
                u["exclusaoSolicitada"] = bool(reg.get("exclusao_solicitada"))
            return self._send_json(lista)

        if parsed.path.startswith("/api/talentos/"):
            try:
                tid = int(parsed.path.rsplit("/", 1)[-1])
            except ValueError:
                return self._send_json({"erro": "ID inválido"}, 400)
            quem = self._exigir()
            if not quem:
                return
            if quem["papel"] != auth_mock.PAPEL_ADMIN and quem["talentoId"] != tid:
                return self._send_json({"erro": "Você só pode ver o seu próprio perfil."}, 403)
            # Perfil real: XP, competências, trilhas, currículo e contato do próprio talento.
            perfil = perfil_de(tid)
            if perfil["novo"] and not perfil["codigo"]:
                # Talento do seed que ainda não tem conta própria (ex.: conta demo #087):
                # devolve o perfil dele em vez de 404 — o painel nunca pode abrir vazio.
                base = next((t for t in TALENTOS if t["id"] == tid), None)
                if base is None:
                    return self._send_json({"erro": "Talento não encontrado"}, 404)
                perfil = dict(base)
                perfil.update({"trilhasIds": base.get("trilhasIds") or [],
                               "desafiosEntregues": 0, "desafiosAprovados": 0, "novo": False,
                               "curriculo": {}})
            completo = perfil_completo(tid)
            perfil.update({"email": completo["email"], "telefone": completo["telefone"],
                           "cep": completo["cep"], "logradouro": completo["logradouro"],
                           "numero": completo["numero"], "complemento": completo["complemento"],
                           "bairro": completo["bairro"], "estado": completo["estado"],
                           "dataNascimento": completo["dataNascimento"], "genero": completo["genero"],
                           "disponibilidade": completo["disponibilidade"],
                           "areaProfissional": completo["areaProfissional"],
                           "fotoUrl": completo["fotoUrl"], "curriculo": completo["curriculo"],
                           "statusModeracao": completo["statusModeracao"]})
            return self._send_json(perfil)

        if parsed.path == "/api/lgpd/perfil":
            quem = self._exigir([auth_mock.PAPEL_TALENTO])
            if not quem:
                return
            return self._send_json(perfil_completo(quem["talentoId"]))

        if parsed.path == "/api/candidaturas":
            quem = self._exigir([auth_mock.PAPEL_TALENTO])
            if not quem:
                return
            return self.do_GET_candidaturas(quem)

        if parsed.path == "/api/estatisticas":
            talentos_demo_ids = {int(t["id"]) for t in TALENTOS}
            reais = [u for u in auth_mock.USUARIOS
                     if u.get("papel") == auth_mock.PAPEL_TALENTO and u.get("talento_id")
                     and u.get("talento_id") not in talentos_demo_ids
                     and u.get("ativo", True) and not u.get("exclusao_solicitada")]
            return self._send_json({"talentos": len(TALENTOS) + len(reais),
                                    "ficticios": len(TALENTOS), "reais": len(reais),
                                    "vagas": len(VAGAS), "trilhas": len(TRILHAS),
                                    "demonstracao": True})

        if parsed.path == "/api/moderacao/perfis":
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            # Fila do admin: só contas de verdade (não os 100 talentos de demonstração).
            fila = [perfil_completo(tid) for tid in PERFIS]
            return self._send_json([x for x in fila if x["statusModeracao"] != "APROVADO"])

        if parsed.path.startswith("/api/moderacao/perfis/"):
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                tid = int(parsed.path.rsplit("/", 1)[-1])
            except ValueError:
                return self._send_json({"erro": "ID inválido"}, 400)
            return self._send_json(perfil_completo(tid))

        if parsed.path == "/api/lgpd/meus-dados":
            quem = self._exigir()
            if not quem:
                return
            usuario = auth_mock.usuario_por_id(quem["usuarioId"]) or {}
            # O titular vê TUDO o que a plataforma guarda dele — o mesmo perfil da tela de edição.
            completo = perfil_completo(usuario["talento_id"]) if usuario.get("talento_id") else {}
            auth_mock.auditar(usuario["id"], "ACESSO_AOS_DADOS", "titular consultou os proprios dados")
            return self._send_json({
                "email": usuario["email"],
                "papel": usuario["papel"],
                "nome": completo.get("nome") or usuario.get("nome_exibicao"),
                "municipio": completo.get("municipio"),
                "codigoAnonimo": completo.get("codigoAnonimo"),
                "xp": completo.get("xp", 0),
                "competencias": [f"{c['nome']} ({c['proficiencia']}%)" for c in (completo.get("competencias") or [])],
                "trilhasConcluidas": completo.get("trilhasConcluidas") or [],
                "curriculo": completo.get("curriculo") or {},
                "perfil": completo,
                "consentimentos": [
                    {"finalidade": c["finalidade"], "versao": c["versao"], "aceito": c["aceito"],
                     "dataAceite": c["data_aceite"], "dataRevogacao": c["data_revogacao"]}
                    for c in auth_mock.consentimentos_de(usuario["id"])
                ],
            })

        if parsed.path == "/api/desafios":
            return self._send_json([{**d, "status": "PENDENTE"} for d in DESAFIOS])

        if parsed.path == "/api/trilhas":
            return self._send_json(TRILHAS)

        if parsed.path == "/api/vagas":
            ativas = []
            for v in VAGAS:
                if v.get("status", "ativa") != "ativa":
                    continue
                item = dict(v)
                item["recrutadorId"] = v.get("recrutadorId")
                ativas.append(item)
            return self._send_json(ativas)

        if parsed.path == "/api/candidaturas/detalhes":
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                vaga_id = int(query.get("vagaId", ["0"])[0])
                talento_id = int(query.get("talentoId", ["0"])[0])
            except (TypeError, ValueError):
                return self._send_json({"erro": "Informe a vaga e o talento."}, 400)
            vaga = next((v for v in VAGAS if int(v.get("id", 0)) == vaga_id), None)
            candidatura = next((c for c in CANDIDATURAS
                                if c.get("vaga_id") == vaga_id and c.get("talento_id") == talento_id), None)
            if not vaga or not candidatura:
                return self._send_json({"erro": "Candidatura não encontrada para esta vaga."}, 404)
            if not auth_mock.pode_ver_vaga(quem, vaga):
                return self._send_json({"erro": "Esta vaga pertence a outro recrutador."}, 403)
            perfil = perfil_de(talento_id)
            competencias = [dict(c) for c in perfil.get("competencias", []) if c.get("validada", True)]
            por_nome = {str(c.get("nome", "")).strip().lower() for c in competencias}
            requisitos = requisitos_vaga(vaga)
            pendentes = [{"nome": nome, "status": "FALTANTE", "pesoExigido": peso}
                         for nome, peso in requisitos if nome.strip().lower() not in por_nome]
            desafios_por_id = {d.get("id"): d for d in DESAFIOS}
            trilhas_por_id = {t.get("id"): t for t in TRILHAS}
            entregas = [s for s in SUBMISSOES if s.get("talento_id") == talento_id]
            iniciadas = {
                desafios_por_id[s.get("desafio_id")].get("trilhaId")
                for s in entregas
                if desafios_por_id.get(s.get("desafio_id"), {}).get("trilhaId") is not None
            }
            concluidas = set(perfil.get("trilhasIds") or [])
            resultado = {
                "candidaturaId": candidatura.get("id"),
                "vagaId": vaga_id,
                "talentoId": talento_id,
                "codigo": perfil.get("codigo"),
                "municipio": perfil.get("municipio"),
                "xp": perfil.get("xp", 0),
                "match": calcular_match(perfil),
                "competenciasValidadas": [
                    {"nome": c.get("nome"), "proficiencia": c.get("proficiencia"), "status": "VALIDADA"}
                    for c in competencias
                ],
                "competenciasPendentes": pendentes,
                "trilhasIniciadas": [
                    {"id": tid, "titulo": trilhas_por_id.get(tid, {}).get("titulo", "Trilha"), "status": "INICIADA"}
                    for tid in sorted(iniciadas)
                ],
                "trilhasConcluidas": [
                    {"id": tid, "titulo": trilhas_por_id.get(tid, {}).get("titulo", "Trilha"), "status": "CONCLUIDA"}
                    for tid in sorted(concluidas)
                ],
                "desafios": [
                    {
                        "id": s.get("id"),
                        "desafioId": s.get("desafio_id"),
                        "titulo": desafios_por_id.get(s.get("desafio_id"), {}).get("titulo", "Desafio"),
                        "status": s.get("status"),
                        "url": s.get("url"),
                        "resumo": s.get("resumo", ""),
                        "notaIA": (s.get("analise_ia") or {}).get("score"),
                        "feedbackIA": (s.get("analise_ia") or {}).get("feedback"),
                        "data": s.get("data", ""),
                    }
                    for s in entregas
                ],
                "ia": avaliacao_ia(perfil, vaga),
            }
            return self._send_json(resultado)

        if parsed.path == "/api/candidaturas/vaga":
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                vid = int(urllib.parse.parse_qs(parsed.query).get("vaga", ["0"])[0])
            except ValueError:
                return self._send_json({"erro": "Vaga inválida"}, 400)
            vaga = next((v for v in VAGAS if v["id"] == vid), None)
            if not vaga:
                return self._send_json({"erro": "Vaga não encontrada"}, 404)
            if not auth_mock.pode_ver_vaga(quem, vaga):
                return self._send_json({"erro": "Esta vaga pertence a outro recrutador."}, 403)
            # Triagem às cegas: código, cidade, XP, match, aderência, competências e leitura da IA.
            # Nome, foto, gênero e CEP nunca saem daqui (RN-07).
            itens = []
            for c in CANDIDATURAS:
                if c["vaga_id"] != vid:
                    continue
                p = perfil_de(c["talento_id"])
                status = c["status"]
                if status == "EM_ANALISE":
                    if agendamento_de(c["talento_id"], vid):
                        status = "ENTREVISTA_MARCADA"
                    elif entrevista_solicitada(c["talento_id"], vid):
                        status = "ENTREVISTA_SOLICITADA"
                itens.append({
                    "candidaturaId": c["id"], "talentoId": c["talento_id"],
                    "vagaId": vid, "vaga": vaga["titulo"], "empresa": vaga.get("empresa", ""),
                    "municipioVaga": vaga.get("municipio", ""),
                    "codigo": p["codigo"], "municipio": p["municipio"],
                    "xp": p["xp"], "status": status, "data": c.get("data", ""),
                    "match": calcular_match(p), "aderencia": aderencia_vaga(p, vaga),
                    "competencias": [{"nome": x["nome"], "proficiencia": x["proficiencia"]}
                                     for x in p["competencias"]],
                    "trilhasConcluidas": len(p["trilhasIds"]),
                    "ia": avaliacao_ia(p, vaga),
                    "entrevista": agendamento_de(c["talento_id"], vid),
                })
            return self._send_json(itens)

        if parsed.path == "/api/ranking":
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            if "vaga" not in query:
                return self._send_json({"erro": "Parâmetro obrigatório: vaga"}, 400)
            vaga = next((v for v in VAGAS if str(v.get("id")) == str(query["vaga"][0])), None)
            if vaga is None:
                return self._send_json({"erro": "Vaga não encontrada"}, 404)
            if not auth_mock.pode_ver_vaga(quem, vaga):
                return self._send_json({"erro": "Esta vaga pertence a outro recrutador."}, 403)
            # Contas de verdade entram no ranking pelo perfil delas; o nome fica oculto até a entrevista.
            candidatos = [t for t in TALENTOS if not eliminado(t["id"])]
            vistos = {t["id"] for t in candidatos}
            for u in auth_mock.USUARIOS:
                if u.get("papel") == auth_mock.PAPEL_TALENTO and u.get("talento_id") not in vistos \
                        and not eliminado(u.get("talento_id")):
                    p = perfil_de(u["talento_id"])
                    candidatos.append({
                        "id": p["id"], "codigo": p["codigo"], "nome": "",
                        "municipio": p["municipio"], "estado": "RS", "xp": p["xp"],
                        "competencias": p["competencias"], "trilhasIds": p["trilhasIds"],
                        "ficticio": False,
                    })
            candidatos_de_verdade = {c["talento_id"] for c in CANDIDATURAS if c["vaga_id"] == vaga["id"]}
            ordenados = sorted(
                candidatos,
                key=lambda t: (calcular_match(t), len(t.get("trilhasIds") or [])),
                reverse=True,
            )
            # RN-07: nunca devolver nome, foto, genero ou cep no ranking
            return self._send_json([
                {
                    "posicao": idx + 1,
                    "talentoId": t["id"],
                    "codigo": t["codigo"],
                    "municipio": t["municipio"],
                    "xp": t["xp"],
                    "match": calcular_match(t),
                    "aderencia": aderencia_vaga(t, vaga),
                    "competencias": [{"nome": x["nome"], "proficiencia": x["proficiencia"]}
                                     for x in t.get("competencias", [])],
                    "trilhasConcluidas": len(t.get("trilhasIds") or []),
                    "ia": avaliacao_ia(t, vaga),
                    "candidatou": t["id"] in candidatos_de_verdade
                }
                for idx, t in enumerate(ordenados)
            ])

        if parsed.path == "/data/seed.json":
            return self._send_json(DATA)

        # Página inexistente: devolve a 404 amigável (o Java faz o mesmo com error/404.html).
        caminho = ROOT / "frontend" / parsed.path.lstrip("/")
        if not parsed.path.startswith("/api/") and not caminho.exists() and "." in parsed.path:
            return self._send_json({"erro": "Página não encontrada"}, 404)
        return super().do_GET()

    def do_GET_candidaturas(self, quem):
        """Candidaturas do próprio talento (vagas em que ele se candidatou)."""
        tid = (quem or {}).get("talentoId")
        minhas = [c for c in CANDIDATURAS if c.get("talento_id") == tid]
        vagas = {v["id"]: v for v in VAGAS}
        itens = []
        for c in minhas:
            status = c.get("status", "EM_ANALISE")
            if status == "EM_ANALISE":
                if agendamento_de(c["talento_id"], c["vaga_id"]):
                    status = "ENTREVISTA_MARCADA"
                elif entrevista_solicitada(c["talento_id"], c["vaga_id"]):
                    status = "ENTREVISTA_SOLICITADA"
            itens.append({"id": c["id"], "vagaId": c["vaga_id"],
                          "vaga": vagas.get(c["vaga_id"], {}).get("titulo", ""),
                          "empresa": vagas.get(c["vaga_id"], {}).get("empresa", ""),
                          "municipio": vagas.get(c["vaga_id"], {}).get("municipio", ""),
                          "modalidade": vagas.get(c["vaga_id"], {}).get("modalidade", ""),
                          "status": status, "data": c.get("data", ""),
             "entrevista": agendamento_de(c["talento_id"], c["vaga_id"])})
        return self._send_json(itens)

    def do_POST_candidatura(self, quem, body):
        """Talento se candidata a uma vaga (uma vez por vaga)."""
        tid = (quem or {}).get("talentoId")
        if not tid:
            return self._send_json({"erro": "Só o talento se candidata."}, 403)
        try:
            vaga_id = int(body.get("vagaId"))
        except (TypeError, ValueError):
            return self._send_json({"erro": "Informe a vaga."}, 400)
        vaga = next((v for v in VAGAS if v["id"] == vaga_id), None)
        if not vaga:
            return self._send_json({"erro": "Vaga não encontrada."}, 404)
        if any(c["talento_id"] == tid and c["vaga_id"] == vaga_id for c in CANDIDATURAS):
            return self._send_json({"erro": "Você já se candidatou a esta vaga."}, 409)
        perfil = perfil_de(tid)
        if perfil.get("statusModeracao") == "BLOQUEADO":
            return self._send_json({"erro": "Seu perfil está bloqueado na conferência: "
                                            "corrija os dados e aguarde a liberação."}, 409)
        CANDIDATURAS.append({"id": len(CANDIDATURAS) + 1, "talento_id": tid, "vaga_id": vaga_id,
                             "status": "EM_ANALISE", "data": auth_mock.agora()})
        auth_mock.auditar(quem["usuarioId"], "CANDIDATURA", "vaga " + str(vaga_id))
        return self._send_json({"sucesso": True, "mensagem": "Candidatura enviada para a vaga " + vaga["titulo"] + "."}, 201)

    def do_POST(self):
        length = int(self.headers.get("Content-Length", 0))
        body = json.loads(self.rfile.read(length) or b"{}")
        parsed = urllib.parse.urlparse(self.path)

        if self.path == "/api/auth/cadastro/codigo":
            email = str(body.get("email") or "").strip().lower()
            if not re.fullmatch(r"[^@\s]+@[^@\s]+\.[^@\s]+", email):
                return self._send_json({"erro": "Informe um e-mail válido."}, 400)
            resposta, status = solicitar_codigo_email(email, None, "REGISTRATION")
            return self._send_json(resposta, status)

        if self.path in ("/api/auth/trocar-senha/codigo", "/api/auth/excluir-conta/codigo"):
            if self.path == "/api/auth/excluir-conta/codigo" and self._exigir_troca_de_senha(self.path):
                return
            papeis = [auth_mock.PAPEL_TALENTO, auth_mock.PAPEL_RECRUTADOR]
            quem = self._exigir(papeis)
            if not quem:
                return
            usuario = auth_mock.usuario_por_id(quem["usuarioId"])
            finalidade = "PASSWORD_CHANGE" if self.path.endswith("/trocar-senha/codigo") else "ACCOUNT_DELETION"
            resposta, status = solicitar_codigo_email(usuario["email"], usuario["id"], finalidade)
            return self._send_json(resposta, status)

        if self.path == "/api/auth/login":
            identificador = str(body.get("identificador") or body.get("email") or body.get("cpf") or "").strip()
            usuario = auth_mock.usuario_por_email(identificador) if "@" in identificador \
                else auth_mock.usuario_por_cpf(identificador)
            if not usuario or not auth_mock.senha_confere(body.get("senha") or "", usuario["senha_hash"]):
                return self._send_json({"erro": "E-mail, CPF ou senha inválidos."}, 401)
            if not usuario["ativo"]:
                return self._send_json({"erro": "Conta desativada. Fale com o administrador da plataforma."}, 401)
            resp = auth_mock.resposta_login(usuario)
            if usuario.get("talento_id"):
                p = perfil_completo(usuario["talento_id"])
                resp.update({"nome": p["nome"] or resp["nome"], "municipio": p["municipio"] or resp["municipio"],
                             "codigo": p["codigoAnonimo"] or resp["codigo"], "estado": p["estado"],
                             "fotoUrl": p["fotoUrl"], "email": p["email"] or resp["email"]})
            return self._send_json(resp)

        if self.path == "/api/auth/cadastro":
            email = str(body.get("email") or "").strip().lower()
            if not consumir_codigo_email(email, None, "REGISTRATION", body.get("codigoEmail")):
                return self._send_json({"erro": "Código de e-mail inválido ou expirado. Solicite outro código."}, 400)
            usuario, erro = auth_mock.cadastrar_talento(body, PROXIMO_CODIGO)
            if erro:
                return self._send_json(erro[1], erro[0])
            resp = auth_mock.resposta_login(usuario)
            if usuario.get("talento_id"):
                p = perfil_completo(usuario["talento_id"])
                resp.update({"nome": p["nome"] or resp["nome"], "municipio": p["municipio"] or resp["municipio"],
                             "codigo": p["codigoAnonimo"] or resp["codigo"], "estado": p["estado"],
                             "fotoUrl": p["fotoUrl"], "email": p["email"] or resp["email"]})
            return self._send_json(resp, 201)

        if parsed.path == "/api/lgpd/consentimentos/marketing":
            quem = self._exigir()
            if not quem:
                return
            aceito = body.get("aceito") is True
            auth_mock.registrar_consentimento(quem["usuarioId"], auth_mock.FINALIDADE_MARKETING, aceito=aceito)
            auth_mock.auditar(quem["usuarioId"], "ESCOLHA_MARKETING", "aceito" if aceito else "recusado")
            return self._send_json({"sucesso": True, "aceito": aceito})

        if self.path == "/api/auth/logout":
            return self._send_json({"mensagem": "Sessão encerrada."})

        if self.path == "/api/auth/trocar-senha":
            quem = self._exigir()
            if not quem:
                return
            usuario = auth_mock.usuario_por_id(quem["usuarioId"])
            if not auth_mock.senha_confere(body.get("senhaAtual") or "", usuario["senha_hash"]):
                return self._send_json({"erro": "Senha atual incorreta."}, 400)
            if len(body.get("novaSenha") or "") < 8:
                return self._send_json({"erro": "A nova senha precisa ter pelo menos 8 caracteres."}, 400)
            if auth_mock.senha_confere(body["novaSenha"], usuario["senha_hash"]):
                return self._send_json({"erro": "A nova senha precisa ser diferente da atual."}, 400)
            if not consumir_codigo_email(usuario["email"], usuario["id"], "PASSWORD_CHANGE", body.get("codigo")):
                return self._send_json({"erro": "Código de e-mail inválido ou expirado. Solicite outro código."}, 400)
            usuario["senha_hash"] = auth_mock.bcrypt_hash(body["novaSenha"])
            usuario["trocar_senha"] = False
            return self._send_json(auth_mock.resposta_login(usuario))

        # DELETE não é enviado por todos os clientes: este POST espelha a mesma regra.
        if self.path == "/api/lgpd/conta/excluir":
            return self.do_DELETE_simulado(body)

        if self.path.startswith("/api/lgpd/consentimentos/") and self.path.endswith("/revogar"):
            quem = self._exigir()
            if not quem:
                return
            finalidade = self.path.split("/")[4].upper()
            # Termos e Política são condição para ter conta: não se revoga (só excluindo a conta).
            if finalidade != auth_mock.FINALIDADE_MARKETING:
                return self._send_json({"erro": "O aceite dos Termos de Uso e da Política de Privacidade não pode ser "
                                                "revogado: ele é condição para manter a conta. Para encerrar, exclua a conta."}, 400)
            auth_mock.revogar_consentimento(quem["usuarioId"], finalidade)
            return self._send_json({"sucesso": True,
                                    "mensagem": "Consentimento revogado. O registro com a data fica guardado como prova."})

        if self.path.startswith("/api/validacao/submissoes/") and self.path.endswith(("/aprovar", "/reprovar")):
            quem = self._exigir([auth_mock.PAPEL_ADMIN, auth_mock.PAPEL_RECRUTADOR])
            if not quem:
                return
            try:
                sid = int(self.path.split("/")[4])
            except (ValueError, IndexError):
                return self._send_json({"erro": "ID inválido"}, 400)
            submissao = next((x for x in SUBMISSOES if x["id"] == sid), None)
            if not submissao:
                return self._send_json({"erro": "Submissão não encontrada"}, 404)
            if quem["papel"] == auth_mock.PAPEL_RECRUTADOR \
                    and not recrutador_tem_candidatura(quem, submissao.get("talento_id")):
                return self._send_json({"erro": "Esta entrega não pertence a uma candidatura das suas vagas."}, 403)
            if self.path.endswith("/reprovar"):
                if submissao.get("xp_creditado") or submissao.get("status") == "APROVADO":
                    return self._send_json({"erro": "Uma entrega aprovada não pode ser reprovada."}, 409)
                submissao["status"] = "REPROVADO"
                perfil = perfil_de(submissao["talento_id"])
                return self._send_json({
                    "submissaoId": sid, "talentoId": submissao["talento_id"],
                    "desafioId": submissao["desafio_id"], "status": "REPROVADO",
                    "mensagem": "Entrega reprovada. Nenhum XP foi creditado; o talento pode enviar outra.",
                    "xpCreditado": 0, "xpTotal": perfil["xp"],
                })
            if submissao.get("status") == "REPROVADO":
                return self._send_json({"erro": "Uma entrega reprovada não pode ser aprovada."}, 409)
            submissao["status"] = "APROVADO"
            ganho, comp = creditar_xp(submissao, body.get("proficiencia"))
            perfil = perfil_de(submissao["talento_id"])
            return self._send_json({
                "submissaoId": sid, "talentoId": submissao["talento_id"],
                "desafioId": submissao["desafio_id"], "urlEntrega": submissao["url"],
                "status": "APROVADO", "dataSubmissao": submissao["data"],
                "mensagem": "Entrega aprovada: XP e competência gravados no perfil." if ganho else
                            "Esta entrega já tinha sido aprovada; o XP não é creditado de novo.",
                "xpCreditado": ganho, "xpTotal": perfil["xp"], "competenciaGravada": comp,
            })

        if self.path == "/api/admin/recrutadores":
            quem = self._exigir([auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            criado, erro = auth_mock.criar_recrutador(body)
            if erro:
                return self._send_json(erro[1], erro[0])
            usuario, senha_temporaria, recrutador_id = criado
            contato = usuario.get("contato") or {}
            return self._send_json({
                "usuarioId": usuario["id"], "recrutadorId": recrutador_id, "email": usuario["email"],
                "senhaTemporaria": senha_temporaria, "trocarSenha": True,
                "mensagem": "Recrutador criado. Entregue a senha temporária por canal privado; ele será obrigado a trocá-la no primeiro acesso.",
                "empresa": usuario["nome_exibicao"], "responsavel": contato.get("responsavel"),
                "emailContato": contato.get("email_contato"), "telefone": contato.get("telefone"),
                "cnpj": contato.get("cnpj"), "site": contato.get("site"),
            }, 201)

        if self.path == "/api/vagas":
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR])
            if not quem:
                return
            titulo_bruto = body.get("titulo")
            municipio_bruto = body.get("municipio")
            modalidade_bruta = body.get("modalidade")
            descricao_bruta = body.get("descricao")
            titulo = titulo_bruto.strip() if isinstance(titulo_bruto, str) else ""
            municipio = municipio_bruto.strip() if isinstance(municipio_bruto, str) else ""
            modalidade = modalidade_bruta.strip().lower() if isinstance(modalidade_bruta, str) else ""
            descricao = descricao_bruta.strip() if isinstance(descricao_bruta, str) else ""
            competencias_recebidas = body.get("competenciasExigidas")
            if not titulo or not municipio or not descricao or not isinstance(competencias_recebidas, list):
                return self._send_json({"erro": "Informe título, município, descrição e competências exigidas."}, 400)
            if len(titulo) > 150 or len(municipio) > 100 or len(descricao) > 3000 or not competencias_recebidas:
                return self._send_json({"erro": "Os dados da vaga estão incompletos ou excedem os limites permitidos."}, 400)
            limites_opcionais = {"faixaSalarial": 100, "tipoContrato": 100, "jornada": 100, "beneficios": 2000}
            for campo, limite in limites_opcionais.items():
                valor = body.get(campo)
                if valor is not None and (not isinstance(valor, str) or len(valor) > limite):
                    return self._send_json({"erro": "Um campo opcional da vaga excede o limite permitido."}, 400)
            if modalidade not in ("presencial", "híbrido", "hibrido", "remoto"):
                return self._send_json({"erro": "Modalidade inválida."}, 400)
            competencias = []
            nomes_competencias = set()
            for item in competencias_recebidas:
                if not isinstance(item, dict):
                    return self._send_json({"erro": "Competência inválida."}, 400)
                nome_bruto = item.get("nome")
                nome = nome_bruto.strip() if isinstance(nome_bruto, str) else ""
                peso = item.get("peso")
                if not nome or len(nome) > 100 or type(peso) is not int or not 1 <= peso <= 100:
                    return self._send_json({"erro": "Cada competência precisa de nome e peso entre 1 e 100."}, 400)
                chave = nome.casefold()
                if chave in nomes_competencias:
                    return self._send_json({"erro": "Não repita competências exigidas na mesma vaga."}, 400)
                nomes_competencias.add(chave)
                competencias.append({"nome": nome, "peso": peso})
            prazo = body.get("prazoCandidatura")
            if prazo:
                if not isinstance(prazo, str):
                    return self._send_json({"erro": "Prazo de candidatura inválido."}, 400)
                try:
                    datetime.date.fromisoformat(prazo)
                except (TypeError, ValueError):
                    return self._send_json({"erro": "Prazo de candidatura inválido."}, 400)
            usuario = auth_mock.usuario_por_id(quem["usuarioId"]) or {}
            empresa = usuario.get("nome_exibicao") or "Empresa"
            vaga = {
                "id": max((int(v.get("id", 0)) for v in VAGAS), default=0) + 1,
                "titulo": titulo, "empresa": empresa, "municipio": municipio,
                "modalidade": "híbrido" if modalidade == "hibrido" else modalidade,
                "status": "ativa",
                "descricao": descricao,
                "competenciasExigidas": competencias,
                "faixaSalarial": (body.get("faixaSalarial") or "").strip() or None,
                "tipoContrato": (body.get("tipoContrato") or "").strip() or None,
                "jornada": (body.get("jornada") or "").strip() or None,
                "beneficios": (body.get("beneficios") or "").strip() or None,
                "prazoCandidatura": prazo,
            }
            VAGAS.append(vaga)
            vaga["recrutadorId"] = quem.get("recrutadorId")
            return self._send_json(vaga, 201)

        if self._exigir_troca_de_senha(self.path):
            return

        # Daqui para baixo tudo exige login e papel.
        if self.path in ("/api/explicar-match", "/api/entrevista-simulada", "/api/validacao-ia", "/api/submissoes"):
            if not self._exigir([auth_mock.PAPEL_TALENTO, auth_mock.PAPEL_ADMIN]):
                return
        if self.path in ("/api/recrutamento/agendar-entrevista", "/api/candidaturas/entrevista/agendar"):
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                vid = int(body.get("vagaId"))
                tid = int(body.get("talentoId"))
            except (TypeError, ValueError):
                return self._send_json({"erro": "Informe a vaga e o talento."}, 400)
            quando = str(body.get("dataHora") or "").strip()
            if not quando:
                return self._send_json({"erro": "Informe a data e a hora da entrevista."}, 400)
            vaga = next((v for v in VAGAS if v["id"] == vid), None)
            if vaga and not auth_mock.pode_ver_vaga(quem, vaga):
                return self._send_json({"erro": "Esta vaga pertence a outro recrutador."}, 403)
            if not any(c["talento_id"] == tid and c["vaga_id"] == vid for c in CANDIDATURAS):
                return self._send_json({"erro": "Candidatura não encontrada para esta vaga."}, 404)
            SOLICITACOES[(tid, vid)] = True
            AGENDAMENTOS[(tid, vid)] = quando
            auth_mock.auditar(quem["usuarioId"], "AGENDAR_ENTREVISTA", f"vaga {vid} talento {tid} {quando}")
            return self._send_json({"sucesso": True, "vagaId": vid, "talentoId": tid, "dataHora": quando,
                                    "mensagem": "Entrevista marcada: o candidato vê o horário em Minhas candidaturas."})

        if self.path in ("/api/recrutamento/decidir-candidatura", "/api/candidaturas/decisao"):
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                vid = int(body.get("vagaId"))
                tid = int(body.get("talentoId"))
            except (TypeError, ValueError):
                return self._send_json({"erro": "Informe a vaga e o talento."}, 400)
            decisao = str(body.get("decisao") or "").upper()
            if decisao not in ("APROVADA", "RECUSADA"):
                return self._send_json({"erro": "Decisão inválida: use APROVADA ou RECUSADA."}, 400)
            cand = next((c for c in CANDIDATURAS if c["talento_id"] == tid and c["vaga_id"] == vid), None)
            if not cand:
                return self._send_json({"erro": "Candidatura não encontrada para esta vaga."}, 404)
            vaga = next((v for v in VAGAS if v["id"] == vid), None)
            if vaga and not auth_mock.pode_ver_vaga(quem, vaga):
                return self._send_json({"erro": "Esta vaga pertence a outro recrutador."}, 403)
            if decisao == "APROVADA" and not agendamento_de(tid, vid):
                return self._send_json({"erro": "Marque a entrevista antes de aprovar o candidato."}, 409)
            cand["status"] = decisao
            auth_mock.auditar(quem["usuarioId"], "DECISAO_CANDIDATURA", f"vaga {vid} talento {tid} -> {decisao}")
            return self._send_json({"sucesso": True, "candidaturaId": cand["id"], "status": decisao,
                                    "mensagem": "Candidato aprovado para a vaga." if decisao == "APROVADA"
                                                else "Candidatura recusada."})

        if self.path == "/api/recrutamento/solicitar-entrevista":
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            # Moderação primeiro: perfil com conteúdo ofensivo ou foto indevida não vai para entrevista.
            tid = int(body.get("talentoId") or 0)
            if not tid:
                achado = next((x for x in TALENTOS if x["codigo"] == body.get("talentoCodigo")), None)
                tid = (achado or {}).get("id") or 0
            alvo = PERFIS.get(tid, {})
            if alvo.get("statusModeracao") == "BLOQUEADO":
                return self._send_json({"erro": "Este perfil está bloqueado pela moderação e não pode seguir para entrevista."}, 409)
            vaga = next((v for v in VAGAS if str(v.get("id")) == str(body.get("vagaId"))), None)
            if vaga is not None and not auth_mock.pode_ver_vaga(quem, vaga):
                return self._send_json({"erro": "Esta vaga pertence a outro recrutador."}, 403)

        if self.path == "/api/explicar-match":
            resultado = chamar_gemini(
                "Explique em português, linguagem neutra sem presumir gênero, em 3 frases, por que este talento combina com a vaga e qual a próxima trilha. "
                f"Talento {body.get('codigo')}, competências validadas {body.get('competencias')}, "
                f"trilhas concluídas {body.get('trilhasConcluidas')}, vaga {body.get('vaga')}, aderência {body.get('aderencia')}%, "
                f"próxima trilha sugerida {body.get('proximaTrilha')}. Responda SOMENTE JSON com explicacao.")
            if resultado:
                resultado["fonte"] = "Gemini"
                return self._send_json(resultado)
            return self._send_json({"fonte": "critérios", "explicacao": f"Você combina com {body.get('vaga')} ({body.get('aderencia')}% de aderência) pelas competências validadas {', '.join(body.get('competencias') or [])} e {body.get('trilhasConcluidas')} trilhas concluídas. Próxima trilha: {body.get('proximaTrilha')}."})

        if self.path == "/api/entrevista-simulada":
            resultado = chamar_gemini(
                f"Gere 3 perguntas de entrevista em português, linguagem neutra, para a vaga {body.get('vaga')}, ligadas a competências comprovadas por entrega prática. Responda SOMENTE JSON com perguntas (lista de 3).")
            if resultado:
                resultado["fonte"] = "Gemini"
                return self._send_json(resultado)
            return self._send_json({"fonte": "critérios", "perguntas": [f"Como você aplicaria suas competências na vaga de {body.get('vaga')}?", "Descreva uma entrega prática com métrica e resultado.", "Qual trilha faria a seguir para aumentar seu match?"]})

        if self.path == "/api/validacao-ia":
            resultado = analisar_com_gemini(body.get("desafioId"), body.get("resumo", ""), body.get("urlEntrega", "")) or analisar_entrega_ia(body.get("desafioId"), body.get("resumo", ""), body.get("urlEntrega", ""))
            link = analisar_link(body.get("urlEntrega", ""), body.get("desafioId"))
            resultado["similaridadeCopia"] = detectar_copia(body.get("resumo", ""))
            if resultado["similaridadeCopia"] >= 80:
                resultado["feedback"] = "Entrega muito parecida com uma entrega anterior (" + str(resultado["similaridadeCopia"]) + "% de similaridade). Mentor deve conferir originalidade."
            resultado["linkAnalise"] = link
            resultado["temLink"] = link["valido"]
            if not link["valido"] or link["relevante"] is False:
                resultado["score"] = min(resultado["score"], 49 if not link["valido"] else 59)
                resultado["veredito"] = "Recomendado para aprovação" if resultado["score"] >= 75 else "Revisar antes de aprovar" if resultado["score"] >= 50 else "Entrega incompleta"
                if link["motivo"] not in resultado.get("feedback", ""):
                    resultado["feedback"] = (resultado.get("feedback", "") + " " + link["motivo"]).strip()
            return self._send_json(resultado)

        if self.path == "/api/candidaturas":
            quem = self._exigir([auth_mock.PAPEL_TALENTO])
            if not quem:
                return
            return self.do_POST_candidatura(quem, body)

        if self.path == "/api/candidaturas/entrevista":
            quem = self._exigir([auth_mock.PAPEL_RECRUTADOR, auth_mock.PAPEL_ADMIN])
            if not quem:
                return
            try:
                vid = int(body.get("vagaId")); tid = int(body.get("talentoId"))
            except (TypeError, ValueError):
                return self._send_json({"erro": "Informe a vaga e o talento."}, 400)
            if not any(c["talento_id"] == tid and c["vaga_id"] == vid for c in CANDIDATURAS):
                return self._send_json({"erro": "Candidatura não encontrada para esta vaga."}, 404)
            SOLICITACOES[(tid, vid)] = True
            return self._send_json({"sucesso": True, "mensagem": "Entrevista solicitada: o candidato já pode ser agendado."})

        if self.path == "/api/submissoes":
            quem = self._exigir([auth_mock.PAPEL_TALENTO])
            if not quem:
                return
            talento_id = quem.get("talentoId")
            if not talento_id:
                return self._send_json({"erro": "Conta de talento inválida."}, 403)
            analise_ia = analisar_entrega_ia(body.get("desafioId"), body.get("resumo", ""), body.get("urlEntrega", ""))
            submissao = {
                "id": 100 + len(SUBMISSOES),
                "talento_id": talento_id,
                "desafio_id": body.get("desafioId"),
                "url": body.get("urlEntrega"),
                "resumo": body.get("resumo", ""),
                "status": "PENDENTE",
                "xp_creditado": False,
                "data": auth_mock.agora(),
                "analise_ia": analise_ia,
            }
            SUBMISSOES.append(submissao)
            return self._send_json({
                "submissaoId": submissao["id"],
                "talentoId": talento_id,
                "desafioId": submissao["desafio_id"],
                "urlEntrega": submissao["url"],
                "status": "PENDENTE",
                "dataSubmissao": submissao["data"],
                "mensagem": "Entrega recebida. O XP entra no seu perfil depois da validação.",
                "xpCreditado": 0,
                "xpTotal": perfil_de(talento_id)["xp"] if talento_id else 0,
                "analiseIA": analise_ia
            }, 201)

        if self.path == "/api/recrutamento/solicitar-entrevista":
            talento = next((x for x in TALENTOS if x["codigo"] == body.get("talentoCodigo")), None)
            if not talento:
                # Talento cadastrado pelo site: identidade vem do cadastro, nunca do seed.
                info = perfil_completo(int(body.get("talentoId") or 0))
                if not info.get("codigoAnonimo"):
                    return self._send_json({"erro": "Talento não encontrado"}, 404)
                talento = {"codigo": info["codigoAnonimo"], "nome": info["nome"], "municipio": info["municipio"]}
            ENTREVISTAS.append({
                "vagaId": body.get("vagaId"),
                "codigo": talento["codigo"],
                "status": "Aguardando agendamento"
            })
            # Contato real do candidato (nunca inventado): vem do perfil salvo no cadastro.
            try:
                SOLICITACOES[(int(body.get("talentoId") or 0), int(body.get("vagaId") or 0))] = True
            except (TypeError, ValueError):
                pass
            info = perfil_completo(int(body.get("talentoId") or 0)) if body.get("talentoId") else {}
            return self._send_json({
                "sucesso": True,
                "vagaId": body.get("vagaId"),
                "talentoCodigo": talento["codigo"],
                "nomeCompleto": talento["nome"],
                "municipio": talento["municipio"],
                "email": info.get("email") or talento.get("email") or "",
                "telefone": info.get("telefone") or talento.get("telefone") or "",
                "mensagem": "Identidade desbloqueada após solicitação de entrevista."
            })

        return self._send_json({"erro": "Endpoint não encontrado"}, 404)


if __name__ == "__main__":
    porta = int(os.environ.get("PORT", "8080"))
    server = ThreadingHTTPServer(("127.0.0.1", porta), VerdeHubHandler)
    print("====================================================")
    print(" VerdeHubSkills pronto para apresentacao!")
    print(f" Acesse no navegador: http://localhost:{porta}")
    print(f" Healthcheck API:     http://localhost:{porta}/actuator/health")
    print(" IA Gemini:           " + ("ATIVA (GEMINI_API_KEY configurada)" if os.environ.get("GEMINI_API_KEY") else "sem chave, usando critérios"))
    print(" Login (demo):        admin@verdehubskills.com.br/admin123")
    print("                      talento@verdehubskills.com.br/talento123")
    print("                      recrutador@nexotecnologia.com.br/recrutador123")
    print(" Mock local de e-mail: " + ("códigos de teste visíveis na tela" if MOSTRAR_CODIGO_DEMO else "configure VERDEHUB_MOCK_SHOW_CODES=true para testes"))
    print("====================================================")
    server.serve_forever()
