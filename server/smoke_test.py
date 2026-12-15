"""Teste de fumaça da API mock local: cobre login, papéis, LGPD, entregas e ranking.

Uso:
    testar.bat
    python server/smoke_test.py 8081       # mock local com VERDEHUB_MOCK_SHOW_CODES=true

Sai com código 1 se alguma verificação falhar — serve para rodar antes de apresentar.
"""
import json, sys, urllib.request

PORT = sys.argv[1] if len(sys.argv) > 1 else "8080"
B = "http://127.0.0.1:" + PORT

def req(method, path, body=None, token=None):
    data = json.dumps(body).encode() if body is not None else None
    r = urllib.request.Request(B+path, data=data, method=method)
    r.add_header("Content-Type","application/json")
    if token: r.add_header("Authorization","Bearer "+token)
    try:
        with urllib.request.urlopen(r) as resp:
            return resp.status, json.loads(resp.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}")
falhas=[]
def ok(cond, nome):
    print(("OK    " if cond else "FALHA ") + nome)
    if not cond: falhas.append(nome)
s,d = req("POST","/api/auth/login",{"email":"admin@verdehubskills.com.br","senha":"admin123"}); A=d.get("accessToken",""); ok(s==200,"login admin")
s,d = req("POST","/api/auth/login",{"email":"recrutador@nexotecnologia.com.br","senha":"recrutador123"}); R=d.get("accessToken",""); ok(s==200,"login recrutador")
s,d = req("GET","/api/candidaturas/vaga?vaga=10",token=R)
seed_candidatura = next((c for c in d if c.get("codigo")=="TALENTO-#042"),{}) if isinstance(d,list) else {}
ok(s==200 and bool(seed_candidatura),
   "candidatura seedada da vaga 10 visível ao recrutador dono")
s,detalhes_seed = req("GET",f"/api/candidaturas/detalhes?vagaId=10&talentoId={seed_candidatura.get('talentoId')}",token=R)
ok(s==200 and detalhes_seed.get("codigo")=="TALENTO-#042" and "nome" not in detalhes_seed,
   "detalhes anônimos da candidatura seedada")
s,d = req("GET","/api/vagas"); ok(s==200 and isinstance(d,list),"catálogo de vagas público")
s,d = req("GET","/api/trilhas"); ok(s==200 and isinstance(d,list) and len(d)>0,"catálogo de trilhas público")
s,d = req("GET","/api/desafios"); ok(s==200 and isinstance(d,list) and len(d)>0,"catálogo de desafios público")
s,d = req("POST","/api/submissoes",{"desafioId":101,"urlEntrega":"https://example.com/anonima","resumo":"sem cadastro"}); ok(s==401,"visitante não envia desafio")
s,d = req("GET","/api/vagas",token=R); ok(s==200 and any(v.get("id")==10 and v.get("recrutadorId")==1 for v in d),
   "catálogo preserva o recrutador dono da vaga seedada")
s,d = req("GET","/api/trilhas",token=R); ok(s==200 and isinstance(d,list) and len(d)>0,"catálogo de trilhas autenticado")
s,codigo_cadastro = req("POST","/api/auth/cadastro/codigo",{"email":"banca@ex.com"})
CODIGO_CADASTRO = codigo_cadastro.get("codigoDemo")
ok(s==200 and bool(CODIGO_CADASTRO),"mock envia código de verificação para cadastro")
s,d = req("POST","/api/auth/cadastro",{"nome":"Banca Teste","email":"banca@ex.com","codigoEmail":CODIGO_CADASTRO,"cpf":"529.982.247-25",
    "senha":"senha12345","municipio":"Porto Alegre","aceiteTermos":True,"aceiteMarketing":False}); T=d.get("accessToken",""); ok(s==201,"cadastro talento com CPF")
ok(d.get("papel")=="TALENTO","cadastro grava TALENTO")
s,d = req("POST","/api/auth/login",{"email":"banca@ex.com","senha":"senha12345"}); ok(s==200,"login talento por e-mail")
s,d = req("POST","/api/auth/login",{"cpf":"529.982.247-25","senha":"senha12345"}); ok(s==200,"login talento por CPF")
s,codigo_hack = req("POST","/api/auth/cadastro/codigo",{"email":"hack@ex.com"})
CODIGO_HACK = codigo_hack.get("codigoDemo")
s,d = req("POST","/api/auth/cadastro",{"nome":"Hack","email":"hack@ex.com","codigoEmail":CODIGO_HACK,"cpf":"11144477735",
    "senha":"senha12345","municipio":"X","aceiteTermos":True,"papel":"ADMIN"}); ok(d.get("papel")=="TALENTO","cliente nao escolhe papel")
s,codigo_cpf_invalido = req("POST","/api/auth/cadastro/codigo",{"email":"cpf-invalido@ex.com"})
s,d = req("POST","/api/auth/cadastro",{"nome":"CPF inválido","email":"cpf-invalido@ex.com","codigoEmail":codigo_cpf_invalido.get("codigoDemo"),"cpf":"111.111.111-11",
    "senha":"senha12345","municipio":"X","aceiteTermos":True}); ok(s==400,"cadastro rejeita CPF inválido")
s,codigo_cpf_duplicado = req("POST","/api/auth/cadastro/codigo",{"email":"cpf-duplicado@ex.com"})
s,d = req("POST","/api/auth/cadastro",{"nome":"CPF duplicado","email":"cpf-duplicado@ex.com","codigoEmail":codigo_cpf_duplicado.get("codigoDemo"),"cpf":"52998224725",
    "senha":"senha12345","municipio":"X","aceiteTermos":True}); ok(s==409,"cadastro rejeita CPF duplicado")
s,d = req("GET","/api/moderacao/perfis",token=R); ok(s==403,"recrutador nao modera")
s,d = req("PATCH","/api/lgpd/perfil",{"nome":"Hack"},token=A); ok(s==403,"admin nao edita perfil de talento")
s,d = req("GET","/api/lgpd/meus-dados",token=T); ok(s==200 and d.get("perfil",{}).get("nome")=="Banca Teste","meus dados do titular")
s,d = req("POST","/api/lgpd/consentimentos/marketing",{"aceito":True},token=T); ok(s==200 and d.get("aceito"),"aceitar novidades")
s,d = req("GET","/api/lgpd/meus-dados",token=T); ok(any(c["finalidade"]=="MARKETING" and c["aceito"] for c in d.get("consentimentos",[])),"consentimento refletido")
s,d = req("POST","/api/lgpd/consentimentos/marketing",{"aceito":False},token=T); ok(s==200,"recusar novidades")
s,d = req("POST","/api/submissoes",{"desafioId":101,"urlEntrega":"https://x/y","resumo":"r"},token=T); ok(s in (200,201),"entrega de desafio")
s,d = req("POST","/api/validacao/submissoes/1/aprovar",None,token=T); ok(s==403,"talento nao aprova entrega")
s,d = req("GET","/api/validacao/minhas-entregas",token=T); ok(s==200 and isinstance(d,list),"notificacoes de entrega")
s,d = req("GET","/api/ranking?vaga=10",token=R)
top = [(x.get("codigo"), round(float(x.get("match", 0)), 1)) for x in d[:3]] if isinstance(d, list) else []
ok(s==200 and top==[("TALENTO-#087",95.5),("TALENTO-#042",86.7),("TALENTO-#115",86.5)],
   "ranking da vaga 10 preserva o top 3 congelado")
s,d = req("GET","/api/ranking?vaga=10",token=T); ok(s==403,"talento nao ve ranking")
s,d = req("GET","/api/estatisticas"); ok(s==200 and d.get("talentos",0)>0,"estatisticas publicas")
s,d = req("GET","/api/moderacao/perfis",token=A); ok(s==200,"fila de moderacao admin")
s,d = req("POST","/api/candidaturas",{"vagaId":10},token=T); ok(s in (200,201),"candidatura a vaga")
s,d = req("POST","/api/candidaturas",{"vagaId":10},token=T); ok(s==409,"candidatura duplicada recusada")
s,d = req("GET","/api/candidaturas",token=T)
minha_candidatura = next((c for c in d if c.get("vagaId")==10),{}) if isinstance(d,list) else {}
ok(s==200 and all(minha_candidatura.get(campo) for campo in
   ("vaga","empresa","municipio","modalidade","status")) and "entrevista" in minha_candidatura,
   "minhas candidaturas mostram vaga e local")
s,d = req("GET","/api/candidaturas/vaga?vaga=10",token=R); ok(s==200,"triagem da vaga (recrutador)")
s,d = req("GET","/api/candidaturas/vaga?vaga=10",token=T); ok(s==403,"talento nao ve triagem")
s,_ = req("POST","/api/vagas",{"titulo":"Vaga sem detalhes","municipio":"Canoas","modalidade":"remoto"},token=R)
ok(s==400,"publicação de vaga exige descrição e competências")
s,vaga = req("POST","/api/vagas",{"titulo":"Vaga de teste de revisão","municipio":"Porto Alegre","modalidade":"remoto",
    "descricao":"Responsabilidades do teste de revisão.","competenciasExigidas":[{"nome":"Análise de dados","peso":70}],
    "faixaSalarial":"R$ 3.000 a R$ 4.000","tipoContrato":"CLT","jornada":"40 horas semanais",
    "beneficios":"Vale-refeição","prazoCandidatura":"2027-01-31"},token=R)
VID = vaga.get("id")
ok(s==201 and VID is not None and vaga.get("descricao") and
   vaga.get("competenciasExigidas")==[{"nome":"Análise de dados","peso":70}] and vaga.get("faixaSalarial")=="R$ 3.000 a R$ 4.000",
   "recrutador publica vaga com detalhes persistidos")
s,vagas_publicas = req("GET","/api/vagas")
vaga_publica = next((v for v in vagas_publicas if v.get("id")==VID),{}) if isinstance(vagas_publicas,list) else {}
ok(s==200 and vaga_publica.get("descricao")==vaga.get("descricao") and
   vaga_publica.get("competenciasExigidas")==vaga.get("competenciasExigidas"),
   "catálogo público devolve detalhes da vaga")
s,d = req("POST","/api/candidaturas",{"vagaId":VID},token=T); ok(s in (200,201),"talento se candidata à vaga do recrutador")
s,d = req("GET",f"/api/candidaturas/vaga?vaga={VID}",token=R)
ok(s==200 and any(c.get("vagaId")==VID and c.get("codigo") for c in d),"recrutador recebe a candidatura da propria vaga")
talento_candidato = next((c for c in d if c.get("vagaId")==VID),{})
s,detalhes = req("GET",f"/api/candidaturas/detalhes?vagaId={VID}&talentoId={talento_candidato.get('talentoId')}",token=R)
ok(s==200 and detalhes.get("codigo") and "nome" not in detalhes and "email" not in detalhes
   and isinstance(detalhes.get("competenciasValidadas"),list)
   and isinstance(detalhes.get("desafios"),list),"detalhes da candidatura sem dados pessoais")
s,d = req("GET",f"/api/candidaturas/detalhes?vagaId={VID}&talentoId={talento_candidato.get('talentoId')}",token=T)
ok(s==403,"talento não consulta detalhes de terceiros")
s,entrega = req("POST","/api/submissoes",{"desafioId":103,"urlEntrega":"https://example.com/entrega-aprovar","resumo":"Evidência para aprovação."},token=T)
SID = entrega.get("submissaoId")
ok(s in (200,201) and SID is not None,"talento envia desafio com resumo")
s,detalhes_com_entrega = req("GET",f"/api/candidaturas/detalhes?vagaId={VID}&talentoId={talento_candidato.get('talentoId')}",token=R)
entrega_no_detalhe = next((x for x in detalhes_com_entrega.get("desafios",[]) if x.get("id")==SID),{}) if isinstance(detalhes_com_entrega,dict) else {}
ok(s==200 and entrega_no_detalhe.get("status")=="PENDENTE","detalhe anônimo inclui entrega pendente com ID para revisão")
s,fila = req("GET","/api/validacao/submissoes",token=R)
item = next((x for x in fila if x.get("id")==SID),{}) if isinstance(fila,list) else {}
ok(s==200 and item.get("resumo")=="Evidência para aprovação." and item.get("url")=="https://example.com/entrega-aprovar"
   and "nome" not in item,"recrutador vê evidência sem identidade")
s,d = req("POST",f"/api/validacao/submissoes/{SID}/aprovar",{"proficiencia":80},token=R)
ok(s==200 and d.get("status")=="APROVADO" and d.get("xpCreditado",d.get("xpGanho",0))>0,"recrutador aprova entrega")
s,entregas = req("GET","/api/validacao/minhas-entregas",token=T)
aprovada = next((x for x in entregas if x.get("id")==SID),{}) if isinstance(entregas,list) else {}
ok(s==200 and aprovada.get("xpGanho")==50,"talento recebe o XP correto do desafio aprovado")
s,entrega = req("POST","/api/submissoes",{"desafioId":104,"urlEntrega":"https://example.com/entrega-reprovar","resumo":"Evidência para reprovação."},token=T)
RID = entrega.get("submissaoId")
s,d = req("POST",f"/api/validacao/submissoes/{RID}/reprovar",None,token=R)
ok(s==200 and d.get("status")=="REPROVADO","recrutador reprova entrega")
# Senha temporária do recrutador criado pelo admin: só a troca é liberada.
s,d = req("POST","/api/admin/recrutadores",{"empresa":"Solaris Energia","responsavel":"Maria",
    "nomeEmpresa":"Solaris Energia","email":"cnpj-invalido@solaris.com.br","cnpj":"11.222.333/0001-44"},token=A)
ok(s==400,"CNPJ com dígitos verificadores inválidos é rejeitado")
s,d = req("POST","/api/admin/recrutadores",{"nomeEmpresa":"CNPJ Repetido","responsavel":"Maria",
    "email":"cnpj-repetido@solaris.com.br","cnpj":"00.000.000/0000-00"},token=A)
ok(s==400,"CNPJ com sequência repetida é rejeitado")
s,d = req("POST","/api/admin/recrutadores",{"nomeEmpresa":"Solaris Energia","responsavel":"Maria",
    "email":"maria@solaris.com.br","cnpj":"11.222.333/0001-81"},token=A)
ok(s==201 and d.get("senhaTemporaria") and d.get("cnpj")=="11.222.333/0001-81","admin cria recrutador com CNPJ válido")
temp = d.get("senhaTemporaria","")
s,d = req("POST","/api/auth/login",{"email":"maria@solaris.com.br","senha":temp})
TN = d.get("accessToken","")
ok(s==200 and d.get("trocarSenha") is True,"login com senha temporaria pede troca")
s,d = req("GET","/api/vagas",token=TN); ok(s==403,"senha temporaria fecha as outras rotas")
s,codigo_temp = req("POST","/api/auth/trocar-senha/codigo",token=TN)
CODIGO_TEMP = codigo_temp.get("codigoDemo")
ok(s==200 and bool(CODIGO_TEMP),"recrutador temporário solicita código de troca")
s,d = req("POST","/api/auth/trocar-senha",{"senhaAtual":"senha-temporaria-incorreta","novaSenha":"NovaSenha123","codigo":CODIGO_TEMP},token=TN)
ok(s==400 and "Senha atual incorreta" in d.get("message",d.get("erro","")),"senha temporária incorreta não é tratada como sessão expirada")
s,d = req("GET","/api/auth/eu",token=TN); ok(s==200 and d.get("trocarSenha") is True,"token temporário permanece válido após erro de senha")
s,d = req("POST","/api/auth/trocar-senha",{"senhaAtual":temp,"novaSenha":"NovaSenha123","codigo":CODIGO_TEMP},token=TN)
ok(s==200 and d.get("trocarSenha") is False,"troca de senha libera o acesso")
s,d = req("GET","/api/vagas",token=d.get("accessToken")); ok(s==200,"novo token acessa painel após troca")
s,d = req("POST","/api/auth/login",{"email":"maria@solaris.com.br","senha":"NovaSenha123"}); TN=d.get("accessToken",""); ok(s==200,"login com a senha nova")
s,d = req("GET","/api/candidaturas/vaga?vaga=10",token=TN); ok(s==403,"novo recrutador não acessa candidaturas de outro dono")
s,d = req("GET","/api/validacao/submissoes",token=TN)
ok(s==200 and all(x.get("id") not in (SID,RID) for x in d),"outro recrutador não vê entregas fora do escopo")
s,vaga_nova = req("POST","/api/vagas",{"titulo":"Vaga do recrutador novo","municipio":"Canoas","modalidade":"remoto",
    "descricao":"Responsabilidades da nova vaga.","competenciasExigidas":[{"nome":"Eficiência energética","peso":60}]},token=TN)
VN = vaga_nova.get("id")
ok(s==201 and VN is not None,"recrutador novo publica vaga vinculada à própria conta")
s,d = req("POST","/api/candidaturas",{"vagaId":VN},token=T); ok(s in (200,201),"talento se candidata à vaga do recrutador novo")
s,d = req("GET",f"/api/candidaturas/vaga?vaga={VN}",token=TN)
ok(s==200 and any(c.get("vagaId")==VN and c.get("codigo") for c in d),
   "recrutador novo recebe a candidatura da própria vaga")
s,d = req("GET",f"/api/candidaturas/vaga?vaga={VID}",token=TN)
ok(s==403,"recrutador novo não acessa candidatura de vaga de outro dono")
s,codigo_talento = req("POST","/api/auth/trocar-senha/codigo",token=T)
CODIGO_TALENTO = codigo_talento.get("codigoDemo")
ok(s==200 and bool(CODIGO_TALENTO),"talento solicita código para trocar senha")
s,d = req("POST","/api/auth/trocar-senha",{"senhaAtual":"senha12345","novaSenha":"TalentoNova123","codigo":CODIGO_TALENTO},token=T)
ok(s==200 and d.get("papel")=="TALENTO","talento troca a própria senha")
s,d = req("POST","/api/auth/login",{"email":"banca@ex.com","senha":"TalentoNova123"})
ok(s==200 and d.get("papel")=="TALENTO","talento entra com a nova senha")
s,d = req("POST","/api/auth/excluir-conta/codigo",token=A); ok(s==403,"admin não solicita código para excluir conta")
s,codigo_exclusao = req("POST","/api/auth/excluir-conta/codigo",token=T)
CODIGO_EXCLUSAO = codigo_exclusao.get("codigoDemo")
ok(s==200 and bool(CODIGO_EXCLUSAO),"talento solicita código de exclusão")
s,d = req("DELETE","/api/lgpd/conta",{"senha":"TalentoNova123","codigo":CODIGO_EXCLUSAO},token=T)
ok(s==200 and d.get("sucesso") is True,"exclusão exige senha e código de e-mail")

print("")
print("FALHAS:", falhas if falhas else "nenhuma")
sys.exit(1 if falhas else 0)
