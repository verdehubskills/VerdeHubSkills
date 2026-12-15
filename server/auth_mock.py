# -*- coding: utf-8 -*-
"""Identidade e acesso do mock: mesmas regras do AuthService Java (ADR 0004).

- Cadastro público cria SEMPRE talento; papel mandado pelo cliente é ignorado.
- Recrutador só nasce pelo admin, com senha temporária e troca obrigatória.
- Conta inativa não autentica.
- Token é assinado com HMAC-SHA256 (mesmo formato HS256 do backend Java), para o
  front exercitar o mesmo fluxo: login -> Authorization: Bearer <token> -> 401/403.

Só demonstração: as contas vivem em memória e o segredo é local.
"""
import base64
import hashlib
import hmac
import json
import os
import re
import secrets
import time

SEGREDO = (os.environ.get("JWT_SECRET") or "verdehubskills-demo-segredo-local-nao-usar-em-producao").encode("utf-8")
EXPIRACAO_MINUTOS = int(os.environ.get("JWT_EXPIRACAO_MINUTOS", "120"))
PAPEL_TALENTO = "TALENTO"
PAPEL_RECRUTADOR = "RECRUTADOR"
PAPEL_ADMIN = "ADMIN"

# Hashes BCrypt das contas de demonstração (senhas abaixo). Só para o mock.
USUARIOS = [
    {"id": 1, "email": "admin@verdehubskills.com.br", "senha_hash": "$2b$10$E0w06bqWMe97XXCo7qEY8ugWFdpndnJH9wDnWRJRkbmFPZp5P3Une",
     "papel": PAPEL_ADMIN, "ativo": True, "pendente": False, "trocar_senha": False,
     "talento_id": None, "recrutador_id": None, "nome_exibicao": "Administrador"},
    {"id": 2, "email": "talento@verdehubskills.com.br", "senha_hash": "$2b$10$3fh3LTfubmRUXpdjkeiXKeJUtq2MrcZ.ChgbIdbZlbKU5y7CWdjaC",
     "papel": PAPEL_TALENTO, "ativo": True, "pendente": False, "trocar_senha": False,
     "talento_id": 2, "recrutador_id": None, "nome_exibicao": "TALENTO-#087"},
    {"id": 3, "email": "recrutador@nexotecnologia.com.br", "senha_hash": "$2b$10$N9jJdgVAl.woyeUdxn0ozeJFUaLJ45PVUTYnh2bRVnOR2sdXlwGCO",
     "papel": PAPEL_RECRUTADOR, "ativo": True, "pendente": False, "trocar_senha": False,
     "talento_id": None, "recrutador_id": 1, "nome_exibicao": "Nexo Tecnologia & Sustentabilidade"},
    {"id": 4, "email": "demo@verdehubskills.com.br", "senha_hash": "$2b$10$/jUl5NgCHmjPup14YqDHB.riqFbtjxLXCVP82n36bdHe48on5TYb.",
     "papel": PAPEL_ADMIN, "ativo": True, "pendente": False, "trocar_senha": False,
     "talento_id": None, "recrutador_id": None, "nome_exibicao": "Administrador (demo)"},
]
PROXIMO_ID = [10]

# LGPD: espelha as tabelas consentimentos e auditoria_tratamento.
VERSAO_DOCUMENTOS = "1.0"
FINALIDADE_TERMOS = "TERMOS_E_PRIVACIDADE"
FINALIDADE_MARKETING = "MARKETING"
CONSENTIMENTOS = []   # {usuario_id, finalidade, versao, aceito, data_aceite, data_revogacao}
AUDITORIA = []        # {usuario_id, acao, detalhe, data}


def agora():
    from datetime import datetime, timezone
    return datetime.now(timezone.utc).isoformat()


def registrar_consentimento(usuario_id, finalidade, aceito=True):
    # Uma escolha por finalidade: registrar de novo substitui a anterior (sem duplicar a linha).
    CONSENTIMENTOS[:] = [c for c in CONSENTIMENTOS
                         if not (c["usuario_id"] == usuario_id and c["finalidade"] == finalidade)]
    CONSENTIMENTOS.append({"usuario_id": usuario_id, "finalidade": finalidade,
                           "versao": VERSAO_DOCUMENTOS, "aceito": bool(aceito),
                           "data_aceite": agora(), "data_revogacao": None})


def consentimentos_de(usuario_id):
    return [c for c in CONSENTIMENTOS if c["usuario_id"] == usuario_id]


def tem_consentimento(usuario_id, finalidade):
    return any(c["usuario_id"] == usuario_id and c["finalidade"] == finalidade and c["aceito"]
               for c in CONSENTIMENTOS)


def revogar_consentimento(usuario_id, finalidade):
    for c in CONSENTIMENTOS:
        if c["usuario_id"] == usuario_id and c["finalidade"] == finalidade and c["aceito"]:
            c["aceito"] = False
            c["data_revogacao"] = agora()
    auditar(usuario_id, "REVOGACAO_CONSENTIMENTO", finalidade)


def auditar(usuario_id, acao, detalhe=""):
    AUDITORIA.append({"usuario_id": usuario_id, "acao": acao,
                      "detalhe": (detalhe or "")[:255], "data": agora()})


def _b64(dados):
    return base64.urlsafe_b64encode(dados).rstrip(b"=").decode("ascii")


def _de_b64(texto):
    return base64.urlsafe_b64decode(texto + "=" * (-len(texto) % 4))


def gerar_token(usuario):
    agora = int(time.time())
    header = _b64(json.dumps({"alg": "HS256", "typ": "JWT"}, separators=(",", ":")).encode())
    payload = _b64(json.dumps({
        "sub": str(usuario["id"]), "email": usuario["email"], "papel": usuario["papel"],
        "talentoId": usuario["talento_id"], "recrutadorId": usuario["recrutador_id"],
        "trocarSenha": usuario["trocar_senha"], "iat": agora,
        "exp": agora + EXPIRACAO_MINUTOS * 60,
    }, separators=(",", ":")).encode())
    assinatura = _b64(hmac.new(SEGREDO, f"{header}.{payload}".encode(), hashlib.sha256).digest())
    return f"{header}.{payload}.{assinatura}"


def ler_token(token):
    """Devolve o payload se a assinatura e a validade conferem; senão None."""
    try:
        header, payload, assinatura = token.split(".")
        esperado = _b64(hmac.new(SEGREDO, f"{header}.{payload}".encode(), hashlib.sha256).digest())
        if not hmac.compare_digest(assinatura, esperado):
            return None
        dados = json.loads(_de_b64(payload))
        if int(dados.get("exp", 0)) < int(time.time()):
            return None
        return dados
    except Exception:
        return None


def usuario_por_email(email):
    email = (email or "").strip().lower()
    return next((u for u in USUARIOS if u["email"] == email), None)

def usuario_por_cpf(cpf):
    normalizado = normalizar_cpf(cpf)
    if not normalizado:
        return None
    return next((u for u in USUARIOS if u.get("cpf") == normalizado), None)

def usuario_por_id(uid):
    return next((u for u in USUARIOS if u["id"] == uid), None)


def quem_e(token):
    """Identidade a partir do header Authorization, no formato do UsuarioAutenticado do Java."""
    dados = ler_token(token or "")
    if not dados:
        return None
    usuario = usuario_por_id(int(dados["sub"]))
    if not usuario or not usuario["ativo"]:
        return None
    return {
        "usuarioId": usuario["id"], "email": usuario["email"], "papel": usuario["papel"],
        "talentoId": usuario["talento_id"], "recrutadorId": usuario["recrutador_id"],
        "trocarSenha": usuario["trocar_senha"],
    }


def resposta_login(usuario):
    return {
        "accessToken": gerar_token(usuario),
        "tokenType": "Bearer",
        "expiraEmMinutos": EXPIRACAO_MINUTOS,
        "usuarioId": usuario["id"],
        "email": usuario["email"],
        "papel": usuario["papel"],
        "talentoId": usuario["talento_id"],
        "recrutadorId": usuario["recrutador_id"],
        "nomeExibicao": usuario["nome_exibicao"],
        "trocarSenha": usuario["trocar_senha"],
        "nome": usuario.get("nome") or "",
        "municipio": usuario.get("municipio") or "",
        "codigo": usuario.get("codigo") or usuario.get("nome_exibicao") or "",
    }

def normalizar_cpf(valor):
    texto = str(valor or "").strip()
    if re.fullmatch(r"[0-9]{11}", texto):
        cpf = texto
    elif re.fullmatch(r"[0-9]{3}\.[0-9]{3}\.[0-9]{3}-[0-9]{2}", texto):
        cpf = re.sub(r"[^0-9]", "", texto)
    else:
        return None
    if len(set(cpf)) == 1:
        return None

    def calcular(base):
        soma = sum(int(digito) * (len(base) + 1 - indice)
                   for indice, digito in enumerate(base))
        resto = soma % 11
        return 0 if resto < 2 else 11 - resto

    if calcular(cpf[:9]) != int(cpf[9]) or calcular(cpf[:10]) != int(cpf[10]):
        return None
    return cpf


def cadastrar_talento(body, proximo_codigo):
    """Cadastro público: sempre TALENTO. Campo papel/role do cliente é ignorado."""
    email = (body.get("email") or "").strip().lower()
    if usuario_por_email(email):
        return None, (409, {"erro": "Este e-mail já está cadastrado. Faça login."})
    cpf = normalizar_cpf(body.get("cpf"))
    if not cpf:
        return None, (400, {"erro": "Informe um CPF válido com 11 dígitos verificadores corretos."})
    if any(u.get("cpf") == cpf for u in USUARIOS):
        return None, (409, {"erro": "Este CPF já está cadastrado. Faça login."})
    senha = body.get("senha") or ""
    if len(senha) < 8:
        return None, (400, {"erro": "A senha precisa ter pelo menos 8 caracteres."})
    if body.get("aceiteTermos") is not True:
        return None, (400, {"erro": "É necessário aceitar os Termos de Uso e a Política de Privacidade."})
    PROXIMO_ID[0] += 1
    talento_id = proximo_codigo[0]
    proximo_codigo[0] += 1
    codigo = f"TALENTO-#{talento_id:03d}"
    usuario = {
        "id": PROXIMO_ID[0], "email": email, "senha_hash": bcrypt_hash(senha),
        "cpf": cpf,
        "papel": PAPEL_TALENTO, "ativo": True, "pendente": False, "trocar_senha": False,
        "talento_id": talento_id, "recrutador_id": None,
        "nome_exibicao": codigo, "nome": (body.get("nome") or "").strip(),
        "municipio": (body.get("municipio") or "").strip(), "codigo": codigo,
    }
    USUARIOS.append(usuario)
    registrar_consentimento(usuario["id"], FINALIDADE_TERMOS)
    # Escolha registrada sempre: aceitou ou recusou as novidades (LGPD: vontade explícita).
    registrar_consentimento(usuario["id"], FINALIDADE_MARKETING, aceito=body.get("aceiteMarketing") is True)
    auditar(usuario["id"], "CADASTRO", "conta de talento criada; consentimento versao " + VERSAO_DOCUMENTOS)
    return usuario, None


def criar_recrutador(body):
    email = (body.get("email") or "").strip().lower()
    if usuario_por_email(email):
        return None, (409, {"erro": "Este e-mail já está cadastrado."})
    cnpj = formatar_cnpj(body.get("cnpj"))
    if not cnpj:
        return None, (400, {"erro": "Informe um CNPJ válido com 14 dígitos e verificadores corretos."})
    PROXIMO_ID[0] += 1
    senha_temporaria = "".join(secrets.choice("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789") for _ in range(12))
    recrutador_id = 900 + PROXIMO_ID[0]
    # Contato da empresa: sem ele o talento não tem como falar com quem publica a vaga.
    contato = {
        "responsavel": (body.get("responsavel") or "").strip(),
        "email_contato": (body.get("emailContato") or email).strip(),
        "telefone": (body.get("telefone") or "").strip(),
        "cnpj": cnpj,
        "site": (body.get("site") or "").strip(),
    }
    usuario = {
        "id": PROXIMO_ID[0], "email": email, "senha_hash": bcrypt_hash(senha_temporaria),
        "papel": PAPEL_RECRUTADOR, "ativo": True, "pendente": False, "trocar_senha": True,
        "talento_id": None, "recrutador_id": recrutador_id,
        "nome_exibicao": (body.get("nomeEmpresa") or "Recrutador"),
        "contato": contato,
    }
    USUARIOS.append(usuario)
    return (usuario, senha_temporaria, recrutador_id), None


def formatar_cnpj(valor):
    valor = str(valor or "").strip()
    if re.fullmatch(r"[0-9]{14}", valor):
        digitos = valor
    elif re.fullmatch(r"[0-9]{2}\.[0-9]{3}\.[0-9]{3}/[0-9]{4}-[0-9]{2}", valor):
        digitos = re.sub(r"[^0-9]", "", valor)
    else:
        return None
    if len(set(digitos)) == 1:
        return None

    def calcular(base, pesos):
        soma = sum(int(digito) * peso for digito, peso in zip(base, pesos))
        resto = soma % 11
        return 0 if resto < 2 else 11 - resto

    primeiro = calcular(digitos[:12], [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2])
    segundo = calcular(digitos[:12] + str(primeiro), [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2])
    if digitos[-2:] != f"{primeiro}{segundo}":
        return None
    return f"{digitos[:2]}.{digitos[2:5]}.{digitos[5:8]}/{digitos[8:12]}-{digitos[12:]}"


def novidades_de(usuario_id):
    """Escolha vigente de MARKETING: "ACEITO", "RECUSADO" ou None (não escolheu)."""
    achado = None
    for c in CONSENTIMENTOS:
        if c.get("usuario_id") == usuario_id and c.get("finalidade") == "MARKETING":
            achado = c
    if achado is None:
        return None
    return "ACEITO" if achado.get("aceito") else "RECUSADO"


def listar_usuarios():
    """Lista para o admin: inclui o contato da empresa recrutadora (dado do recrutador)."""
    saida = []
    for u in USUARIOS:
        contato = u.get("contato") or {}
        saida.append({
            "id": u["id"], "email": u["email"], "papel": u["papel"], "ativo": u["ativo"],
            "pendente": u["pendente"], "trocarSenha": u["trocar_senha"],
            "nomeExibicao": u["nome_exibicao"], "talentoId": u["talento_id"],
            "recrutadorId": u["recrutador_id"],
            "empresa": u["nome_exibicao"] if u["papel"] == PAPEL_RECRUTADOR else None,
            "responsavel": contato.get("responsavel"),
            "emailContato": contato.get("email_contato"),
            "telefone": contato.get("telefone"),
            # O admin precisa saber se o titular aceitou receber novidades (LGPD).
            "novidades": novidades_de(u["id"]),
        })
    return saida


def definir_ativo(usuario_id, ativo, quem):
    usuario = usuario_por_id(usuario_id)
    if not usuario:
        return None, (404, {"erro": "Usuário não encontrado."})
    if usuario["id"] == quem["usuarioId"] and not ativo:
        return None, (400, {"erro": "Você não pode desativar a própria conta."})
    usuario["ativo"] = bool(ativo)
    return [u for u in listar_usuarios() if u["id"] == usuario_id][0], None


# ---------------------------------------------------------------- BCrypt
# bcryptjs não está disponível no Python; usamos um PBKDF2 para o mock e comparamos
# também com hashes BCrypt conhecidos quando a senha for uma das contas de demonstração.
_SENHAS_CONHECIDAS = {
    "admin123": "$2b$10$E0w06bqWMe97XXCo7qEY8ugWFdpndnJH9wDnWRJRkbmFPZp5P3Une",
    "talento123": "$2b$10$3fh3LTfubmRUXpdjkeiXKeJUtq2MrcZ.ChgbIdbZlbKU5y7CWdjaC",
    "recrutador123": "$2b$10$N9jJdgVAl.woyeUdxn0ozeJFUaLJ45PVUTYnh2bRVnOR2sdXlwGCO",
    "demo1234": "$2b$10$/jUl5NgCHmjPup14YqDHB.riqFbtjxLXCVP82n36bdHe48on5TYb.",
}


def bcrypt_hash(senha):
    """Hash de demonstração do mock (PBKDF2), só para contas criadas em memória."""
    sal = secrets.token_hex(8)
    derivada = hashlib.pbkdf2_hmac("sha256", senha.encode("utf-8"), sal.encode("utf-8"), 120_000)
    return "mock$" + sal + "$" + derivada.hex()


def senha_confere(senha, hash_guardado):
    if hash_guardado.startswith("mock$"):
        _, sal, esperado = hash_guardado.split("$", 2)
        derivada = hashlib.pbkdf2_hmac("sha256", senha.encode("utf-8"), sal.encode("utf-8"), 120_000).hex()
        return hmac.compare_digest(derivada, esperado)
    # contas de demonstração: compara com o hash BCrypt conhecido da senha
    return _SENHAS_CONHECIDAS.get(senha) == hash_guardado


def pode_ver_vaga(quem, vaga):
    """Recrutador vê as vagas atribuídas ao seu ID; admin vê todas."""
    if not quem:
        return False
    if quem["papel"] == PAPEL_ADMIN:
        return True
    if quem["papel"] != PAPEL_RECRUTADOR:
        return False
    dono = vaga.get("recrutadorId")
    return dono is not None and int(dono) == int(quem.get("recrutadorId") or 0)
