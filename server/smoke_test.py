"""Teste de fumaça da API (mock ou Java): cobre login, papéis, LGPD, entregas e ranking.

Uso:
    python server/smoke_test.py            # usa http://127.0.0.1:8080
    python server/smoke_test.py 8081       # outra porta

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
s,d = req("POST","/api/auth/cadastro",{"nome":"Banca Teste","email":"banca@ex.com","senha":"senha12345","municipio":"Porto Alegre","aceiteTermos":True,"aceiteMarketing":False}); T=d.get("accessToken",""); ok(s==201,"cadastro talento")
ok(d.get("papel")=="TALENTO","cadastro grava TALENTO")
s,d = req("POST","/api/auth/cadastro",{"nome":"Hack","email":"hack@ex.com","senha":"senha12345","municipio":"X","aceiteTermos":True,"papel":"ADMIN"}); ok(d.get("papel")=="TALENTO","cliente nao escolhe papel")
s,d = req("GET","/api/moderacao/perfis",token=R); ok(s==403,"recrutador nao modera")
s,d = req("PATCH","/api/lgpd/perfil",{"nome":"Hack"},token=A); ok(s==403,"admin nao edita perfil de talento")
s,d = req("GET","/api/lgpd/meus-dados",token=T); ok(s==200 and d.get("perfil",{}).get("nome")=="Banca Teste","meus dados do titular")
s,d = req("POST","/api/lgpd/consentimentos/marketing",{"aceito":True},token=T); ok(s==200 and d.get("aceito"),"aceitar novidades")
s,d = req("GET","/api/lgpd/meus-dados",token=T); ok(any(c["finalidade"]=="MARKETING" and c["aceito"] for c in d.get("consentimentos",[])),"consentimento refletido")
s,d = req("POST","/api/lgpd/consentimentos/marketing",{"aceito":False},token=T); ok(s==200,"recusar novidades")
s,d = req("POST","/api/submissoes",{"desafioId":101,"urlEntrega":"https://x/y","resumo":"r"},token=T); ok(s in (200,201),"entrega de desafio")
s,d = req("POST","/api/validacao/submissoes/1/aprovar",None,token=T); ok(s==403,"talento nao aprova entrega")
s,d = req("GET","/api/validacao/minhas-entregas",token=T); ok(s==200 and isinstance(d,list),"notificacoes de entrega")
s,d = req("GET","/api/ranking?vaga=10",token=R); ok(s==200 and len(d)>0,"ranking do recrutador")
s,d = req("GET","/api/ranking?vaga=10",token=T); ok(s==403,"talento nao ve ranking")
s,d = req("GET","/api/estatisticas"); ok(s==200 and d.get("talentos",0)>0,"estatisticas publicas")
s,d = req("GET","/api/moderacao/perfis",token=A); ok(s==200,"fila de moderacao admin")
s,d = req("POST","/api/candidaturas",{"vagaId":10},token=T); ok(s in (200,201),"candidatura a vaga")
s,d = req("POST","/api/candidaturas",{"vagaId":10},token=T); ok(s==409,"candidatura duplicada recusada")
s,d = req("GET","/api/candidaturas",token=T); ok(s==200 and any(c["vagaId"]==10 for c in d),"minhas candidaturas")
s,d = req("GET","/api/candidaturas/vaga?vaga=10",token=R); ok(s==200,"triagem da vaga (recrutador)")
s,d = req("GET","/api/candidaturas/vaga?vaga=10",token=T); ok(s==403,"talento nao ve triagem")
# Senha temporária do recrutador criado pelo admin: só a troca é liberada.
s,d = req("POST","/api/admin/recrutadores",{"empresa":"Solaris Energia","responsavel":"Maria",
    "email":"maria@solaris.com.br","cnpj":"11.222.333/0001-44"},token=A)
ok(s==201 and d.get("senhaTemporaria"),"admin cria recrutador com senha temporaria")
temp = d.get("senhaTemporaria","")
s,d = req("POST","/api/auth/login",{"email":"maria@solaris.com.br","senha":temp})
TN = d.get("accessToken","")
ok(s==200 and d.get("trocarSenha") is True,"login com senha temporaria pede troca")
s,d = req("GET","/api/vagas",token=TN); ok(s==403,"senha temporaria fecha as outras rotas")
s,d = req("POST","/api/auth/trocar-senha",{"senhaAtual":temp,"novaSenha":"NovaSenha123"},token=TN)
ok(s==200 and d.get("trocarSenha") is False,"troca de senha libera o acesso")
s,d = req("POST","/api/auth/login",{"email":"maria@solaris.com.br","senha":"NovaSenha123"}); ok(s==200,"login com a senha nova")

print("")
print("FALHAS:", falhas if falhas else "nenhuma")
sys.exit(1 if falhas else 0)
