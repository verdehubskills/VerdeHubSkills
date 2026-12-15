if (new URLSearchParams(location.search).get("reset") === "1") {
  localStorage.removeItem("vhs-entrevistas");
  localStorage.removeItem("vhs-submissoes");
}
try {
  if (!localStorage.getItem("vhs-limpo-v2")) {
    localStorage.removeItem("vhs-entrevistas");
    localStorage.removeItem("vhs-submissoes");
    localStorage.setItem("vhs-limpo-v2", "1");
  }
} catch (_) {}
function limparDemonstracao() {
  localStorage.removeItem("vhs-entrevistas");
  localStorage.removeItem("vhs-submissoes");
  location.reload();
}

const API = window.location.protocol.startsWith("http") ? window.location.origin : "http://localhost:8080";

const FALLBACK = {
  talentos: [
    {
      id: 2,
      codigo: "TALENTO-#087",
      nome: "Mariana Machado",
      municipio: "Canoas",
      estado: "RS",
      xp: 290,
      competencias: [
        { nome: "Organização", proficiencia: 95, validada: true },
        { nome: "Comunicação", proficiencia: 96, validada: true }
      ],
      match: 95.5,
      trilhasConcluidas: 6,
      trilhasIds: [1, 3, 6, 8, 9, 10]
    },
    {
      id: 1,
      codigo: "TALENTO-#042",
      nome: "Andrey Gomes Goulart",
      municipio: "Canoas",
      estado: "RS",
      xp: 350,
      competencias: [
        { nome: "Resolução de Problemas", proficiencia: 90, validada: true },
        { nome: "Eficiência Energética", proficiencia: 88, validada: true },
        { nome: "Análise de Dados", proficiencia: 82, validada: true }
      ],
      match: 86.7,
      trilhasConcluidas: 5,
      trilhasIds: [1, 2, 4, 5, 7]
    },
    {
      id: 3,
      codigo: "TALENTO-#115",
      nome: "Ronaldo Silva",
      municipio: "Esteio",
      estado: "RS",
      xp: 410,
      competencias: [
        { nome: "Automação", proficiencia: 89, validada: true },
        { nome: "Energia Solar", proficiencia: 84, validada: true }
      ],
      match: 86.5,
      trilhasConcluidas: 4,
      trilhasIds: [2, 4, 5, 7]
    },
    {
      id: 1243,
      codigo: "TALENTO-#243",
      nome: "Bruno Barbosa",
      municipio: "Rio de Janeiro",
      estado: "RJ",
      xp: 296,
      nivel: 2,
      competencias: [
        { nome: "Organização", proficiencia: 83, validada: true },
        { nome: "Automação", proficiencia: 84, validada: true },
        { nome: "Análise de Dados", proficiencia: 82, validada: true }
      ],
      match: 83.0,
      ficticio: true,
      trilhasConcluidas: 3,
      trilhasIds: [3, 6, 7],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1220,
      codigo: "TALENTO-#220",
      nome: "Juliana Dias",
      municipio: "São Paulo",
      estado: "SP",
      xp: 109,
      nivel: 1,
      competencias: [
        { nome: "Eficiência Energética", proficiencia: 83, validada: true },
        { nome: "Análise de Dados", proficiencia: 81, validada: true }
      ],
      match: 82.0,
      ficticio: true,
      trilhasConcluidas: 4,
      trilhasIds: [4, 6, 9, 10],
      area_profissional: "Energia e Sustentabilidade",
      disponibilidade: "Disponível"
    },
    {
      id: 1249,
      codigo: "TALENTO-#249",
      nome: "Nicolas Santos",
      municipio: "Rio de Janeiro",
      estado: "RJ",
      xp: 207,
      nivel: 2,
      competencias: [
        { nome: "Comunicação", proficiencia: 80, validada: true },
        { nome: "Análise de Dados", proficiencia: 84, validada: true }
      ],
      match: 82.0,
      ficticio: true,
      trilhasConcluidas: 1,
      trilhasIds: [3],
      area_profissional: "Comunicação e Impacto",
      disponibilidade: "Disponível"
    },
    {
      id: 1263,
      codigo: "TALENTO-#263",
      nome: "Daniela Santos",
      municipio: "Curitiba",
      estado: "PR",
      xp: 297,
      nivel: 1,
      competencias: [
        { nome: "Energia Solar", proficiencia: 83, validada: true },
        { nome: "Resolução de Problemas", proficiencia: 79, validada: true },
        { nome: "Eficiência Energética", proficiencia: 82, validada: true }
      ],
      match: 81.3,
      ficticio: true,
      trilhasConcluidas: 2,
      trilhasIds: [2, 7],
      area_profissional: "Energia Solar",
      disponibilidade: "Disponível"
    },
    {
      id: 1248,
      codigo: "TALENTO-#248",
      nome: "Fernanda Teixeira",
      municipio: "Rio de Janeiro",
      estado: "RJ",
      xp: 291,
      nivel: 1,
      competencias: [
        { nome: "Energia Solar", proficiencia: 80, validada: true },
        { nome: "Resolução de Problemas", proficiencia: 80, validada: true }
      ],
      match: 80.0,
      ficticio: true,
      trilhasConcluidas: 0,
      trilhasIds: [],
      area_profissional: "Energia Solar",
      disponibilidade: "Disponível"
    },
    {
      id: 1209,
      codigo: "TALENTO-#209",
      nome: "Caio Oliveira",
      municipio: "Esteio",
      estado: "RS",
      xp: 167,
      nivel: 3,
      competencias: [
        { nome: "Análise de Dados", proficiencia: 77, validada: true },
        { nome: "Energia Solar", proficiencia: 84, validada: true },
        { nome: "Resolução de Problemas", proficiencia: 76, validada: true }
      ],
      match: 79.0,
      ficticio: true,
      trilhasConcluidas: 0,
      trilhasIds: [],
      area_profissional: "Dados e ESG",
      disponibilidade: "Disponível"
    },
    {
      id: 1271,
      codigo: "TALENTO-#271",
      nome: "Helena Mendes",
      municipio: "Curitiba",
      estado: "PR",
      xp: 192,
      nivel: 2,
      competencias: [
        { nome: "Organização", proficiencia: 80, validada: true },
        { nome: "Comunicação", proficiencia: 74, validada: true },
        { nome: "Resolução de Problemas", proficiencia: 83, validada: true }
      ],
      match: 79.0,
      ficticio: true,
      trilhasConcluidas: 1,
      trilhasIds: [3],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1281,
      codigo: "TALENTO-#281",
      nome: "Helena Barbosa",
      municipio: "Recife",
      estado: "PE",
      xp: 234,
      nivel: 3,
      competencias: [
        { nome: "Eficiência Energética", proficiencia: 77, validada: true },
        { nome: "Organização", proficiencia: 81, validada: true }
      ],
      match: 79.0,
      ficticio: true,
      trilhasConcluidas: 2,
      trilhasIds: [1, 10],
      area_profissional: "Energia e Sustentabilidade",
      disponibilidade: "Disponível"
    },
    {
      id: 1212,
      codigo: "TALENTO-#212",
      nome: "Olivia Costa",
      municipio: "Canoas",
      estado: "RS",
      xp: 215,
      nivel: 1,
      competencias: [
        { nome: "Energia Solar", proficiencia: 67, validada: true },
        { nome: "Comunicação", proficiencia: 83, validada: true },
        { nome: "Automação", proficiencia: 84, validada: true }
      ],
      match: 78.0,
      ficticio: true,
      trilhasConcluidas: 2,
      trilhasIds: [1, 3],
      area_profissional: "Energia Solar",
      disponibilidade: "Disponível"
    },
    {
      id: 1219,
      codigo: "TALENTO-#219",
      nome: "Alice Oliveira",
      municipio: "São Paulo",
      estado: "SP",
      xp: 245,
      nivel: 2,
      competencias: [
        { nome: "Resolução de Problemas", proficiencia: 79, validada: true },
        { nome: "Energia Solar", proficiencia: 84, validada: true },
        { nome: "Organização", proficiencia: 71, validada: true }
      ],
      match: 78.0,
      ficticio: true,
      trilhasConcluidas: 3,
      trilhasIds: [1, 4, 7],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1236,
      codigo: "TALENTO-#236",
      nome: "Helena Oliveira",
      municipio: "São Paulo",
      estado: "SP",
      xp: 100,
      nivel: 3,
      competencias: [
        { nome: "Automação", proficiencia: 83, validada: true },
        { nome: "Eficiência Energética", proficiencia: 73, validada: true }
      ],
      match: 78.0,
      ficticio: true,
      trilhasConcluidas: 4,
      trilhasIds: [4, 5, 8, 9],
      area_profissional: "Automação",
      disponibilidade: "Disponível"
    },
    {
      id: 1230,
      codigo: "TALENTO-#230",
      nome: "Thiago Barbosa",
      municipio: "São Paulo",
      estado: "SP",
      xp: 105,
      nivel: 3,
      competencias: [
        { nome: "Automação", proficiencia: 69, validada: true },
        { nome: "Energia Solar", proficiencia: 80, validada: true },
        { nome: "Eficiência Energética", proficiencia: 82, validada: true }
      ],
      match: 77.0,
      ficticio: true,
      trilhasConcluidas: 4,
      trilhasIds: [2, 7, 8, 10],
      area_profissional: "Automação",
      disponibilidade: "Disponível"
    },
    {
      id: 1203,
      codigo: "TALENTO-#203",
      nome: "Thiago Lima",
      municipio: "Esteio",
      estado: "RS",
      xp: 192,
      nivel: 2,
      competencias: [
        { nome: "Organização", proficiencia: 77, validada: true },
        { nome: "Energia Solar", proficiencia: 75, validada: true }
      ],
      match: 76.0,
      ficticio: true,
      trilhasConcluidas: 5,
      trilhasIds: [1, 6, 7, 8, 10],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1225,
      codigo: "TALENTO-#225",
      nome: "Bruno Dias",
      municipio: "São Paulo",
      estado: "SP",
      xp: 114,
      nivel: 1,
      competencias: [
        { nome: "Eficiência Energética", proficiencia: 77, validada: true },
        { nome: "Resolução de Problemas", proficiencia: 75, validada: true }
      ],
      match: 76.0,
      ficticio: true,
      trilhasConcluidas: 4,
      trilhasIds: [1, 2, 3, 8],
      area_profissional: "Energia e Sustentabilidade",
      disponibilidade: "Disponível"
    },
    {
      id: 1221,
      codigo: "TALENTO-#221",
      nome: "Caio Santos",
      municipio: "São Paulo",
      estado: "SP",
      xp: 352,
      nivel: 1,
      competencias: [
        { nome: "Eficiência Energética", proficiencia: 70, validada: true },
        { nome: "Comunicação", proficiencia: 81, validada: true }
      ],
      match: 75.5,
      ficticio: true,
      trilhasConcluidas: 2,
      trilhasIds: [2, 4],
      area_profissional: "Energia e Sustentabilidade",
      disponibilidade: "Disponível"
    },
    {
      id: 1228,
      codigo: "TALENTO-#228",
      nome: "Daniela Almeida",
      municipio: "São Paulo",
      estado: "SP",
      xp: 286,
      nivel: 3,
      competencias: [
        { nome: "Resolução de Problemas", proficiencia: 76, validada: true },
        { nome: "Comunicação", proficiencia: 75, validada: true },
        { nome: "Eficiência Energética", proficiencia: 75, validada: true }
      ],
      match: 75.3,
      ficticio: true,
      trilhasConcluidas: 3,
      trilhasIds: [1, 3, 6],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1262,
      codigo: "TALENTO-#262",
      nome: "Vitoria Dias",
      municipio: "Curitiba",
      estado: "PR",
      xp: 276,
      nivel: 2,
      competencias: [
        { nome: "Organização", proficiencia: 68, validada: true },
        { nome: "Eficiência Energética", proficiencia: 83, validada: true },
        { nome: "Automação", proficiencia: 75, validada: true }
      ],
      match: 75.3,
      ficticio: true,
      trilhasConcluidas: 1,
      trilhasIds: [2],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1279,
      codigo: "TALENTO-#279",
      nome: "Daniela Santos",
      municipio: "Recife",
      estado: "PE",
      xp: 163,
      nivel: 2,
      competencias: [
        { nome: "Resolução de Problemas", proficiencia: 74, validada: true },
        { nome: "Análise de Dados", proficiencia: 74, validada: true },
        { nome: "Energia Solar", proficiencia: 78, validada: true }
      ],
      match: 75.3,
      ficticio: true,
      trilhasConcluidas: 3,
      trilhasIds: [6, 7, 9],
      area_profissional: "Operações Sustentáveis",
      disponibilidade: "Disponível"
    },
    {
      id: 1276,
      codigo: "TALENTO-#276",
      nome: "Bruno Gomes",
      municipio: "Curitiba",
      estado: "PR",
      xp: 194,
      nivel: 3,
      competencias: [
        { nome: "Automação", proficiencia: 78, validada: true },
        { nome: "Eficiência Energética", proficiencia: 72, validada: true }
      ],
      match: 75.0,
      ficticio: true,
      trilhasConcluidas: 0,
      trilhasIds: [],
      area_profissional: "Automação",
      disponibilidade: "Disponível"
    },
    {
      id: 1233,
      codigo: "TALENTO-#233",
      nome: "Eduardo Dias",
      municipio: "São Paulo",
      estado: "SP",
      xp: 231,
      nivel: 1,
      competencias: [
        { nome: "Comunicação", proficiencia: 76, validada: true },
        { nome: "Resolução de Problemas", proficiencia: 77, validada: true },
        { nome: "Organização", proficiencia: 70, validada: true }
      ],
      match: 74.3,
      ficticio: true,
      trilhasConcluidas: 4,
      trilhasIds: [5, 6, 9, 10],
      area_profissional: "Comunicação e Impacto",
      disponibilidade: "Disponível"
    }
  ],
  desafios: [
    { id: 101, trilhaId: 2, titulo: "Auditoria Básica de Consumo Solar", nivel: 1, xpRecompensa: 25, status: "Aprovado" },
    { id: 102, trilhaId: 3, titulo: "Mapeie o impacto ambiental", nivel: 2, xpRecompensa: 35, status: "Pendente" },
    { id: 103, trilhaId: 1, titulo: "Crie um painel de indicadores ESG", nivel: 3, xpRecompensa: 50, status: "Pendente" },
    { id: 104, trilhaId: 4, titulo: "Dimensione um sistema solar residencial", nivel: 2, xpRecompensa: 50, status: "Pendente" },
    { id: 105, trilhaId: 5, titulo: "Automatize uma planilha de consumo", nivel: 2, xpRecompensa: 60, status: "Pendente" },
    { id: 106, trilhaId: 6, titulo: "Monte um relatório ESG de uma página", nivel: 2, xpRecompensa: 50, status: "Pendente" },
    { id: 107, trilhaId: 7, titulo: "Simule uma rede inteligente de bairro", nivel: 2, xpRecompensa: 65, status: "Pendente" },
    { id: 108, trilhaId: 8, titulo: "Mapeie a logística reversa de embalagens", nivel: 2, xpRecompensa: 45, status: "Pendente" },
    { id: 109, trilhaId: 9, titulo: "Plano de redução de resíduos do comércio local", nivel: 2, xpRecompensa: 35, status: "Pendente" },
    { id: 110, trilhaId: 10, titulo: "Apresente seu perfil em 2 minutos", nivel: 2, xpRecompensa: 30, status: "Pendente" },
    { id: 111, trilhaId: 11, titulo: "Compare energia eólica e solar na sua cidade", nivel: 2, xpRecompensa: 55, status: "Pendente" },
    { id: 112, trilhaId: 12, titulo: "Proponha uma rota de mobilidade sustentável", nivel: 2, xpRecompensa: 45, status: "Pendente" },
    { id: 113, trilhaId: 13, titulo: "Planeje uma horta urbana comunitária", nivel: 2, xpRecompensa: 40, status: "Pendente" },
    { id: 114, trilhaId: 14, titulo: "Código de ética para um projeto de impacto", nivel: 2, xpRecompensa: 35, status: "Pendente" }
  ],
  vagas: [
    { id: 10, titulo: "Técnico em Eficiência Energética & Solar", empresa: "Nexo Tecnologia & Sustentabilidade", municipio: "Canoas", estado: "RS", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [2, 4], requisitos: [["Eficiência Energética", 50], ["Energia Solar", 30], ["Resolução de Problemas", 20]] },
    { id: 11, titulo: "Assistente de Dados & Sustentabilidade", empresa: "Raiz Circular", municipio: "Esteio", estado: "RS", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [1, 5], requisitos: [["Análise de Dados", 50], ["Automação", 30], ["Organização", 20]] },
    { id: 12, titulo: "Analista Júnior de Indicadores ESG", empresa: "EcoGrid Brasil", municipio: "São Paulo", estado: "SP", modalidade: "remoto", status: "ativa", trilhasRelacionadas: [1, 6], requisitos: [["Análise de Dados", 40], ["Organização", 30], ["Comunicação", 30]] },
    { id: 13, titulo: "Técnico em Automação e Smart Grids", empresa: "Solaris Engenharia", municipio: "Curitiba", estado: "PR", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [4, 7], requisitos: [["Automação", 50], ["Eficiência Energética", 30], ["Resolução de Problemas", 20]] },
    { id: 14, titulo: "Especialista em Economia Circular", empresa: "VerdeData Analytics", municipio: "Recife", estado: "PE", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [3, 8], requisitos: [["Organização", 40], ["Comunicação", 30], ["Resolução de Problemas", 30]] },
    { id: 15, titulo: "Coordenador de Logística Reversa", empresa: "EcoGrid Brasil", municipio: "Porto Alegre", estado: "RS", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [8, 9], requisitos: [["Organização", 40], ["Resolução de Problemas", 40], ["Comunicação", 20]] },
    { id: 16, titulo: "Analista de Inventário de Carbono", empresa: "EcoGrid Brasil", municipio: "Belo Horizonte", estado: "MG", modalidade: "remoto", status: "ativa", trilhasRelacionadas: [1, 6], requisitos: [["Análise de Dados", 50], ["Organização", 30], ["Comunicação", 20]] },
    { id: 17, titulo: "Desenvolvedor Back-end GreenTech", empresa: "VerdeData Analytics", municipio: "Florianópolis", estado: "SC", modalidade: "remoto", status: "ativa", trilhasRelacionadas: [1, 5], requisitos: [["Automação", 40], ["Análise de Dados", 40], ["Resolução de Problemas", 20]] },
    { id: 18, titulo: "Técnico em Energia Eólica", empresa: "Solaris Engenharia", municipio: "Fortaleza", estado: "CE", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [4, 11], requisitos: [["Energia Solar", 40], ["Eficiência Energética", 40], ["Resolução de Problemas", 20]] },
    { id: 19, titulo: "Assistente de Mobilidade Sustentável", empresa: "Nexo Tecnologia & Sustentabilidade", municipio: "Porto Alegre", estado: "RS", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [12, 3], requisitos: [["Resolução de Problemas", 40], ["Organização", 30], ["Comunicação", 30]] },
    { id: 20, titulo: "Educador Ambiental Comunitário", empresa: "Raiz Circular", municipio: "Salvador", estado: "BA", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [9, 10], requisitos: [["Comunicação", 50], ["Organização", 30], ["Resolução de Problemas", 20]] },
    { id: 21, titulo: "Analista de Compras Sustentáveis", empresa: "VerdeData Analytics", municipio: "São Paulo", estado: "SP", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [8, 14], requisitos: [["Organização", 40], ["Análise de Dados", 30], ["Comunicação", 30]] },
    { id: 22, titulo: "Técnico em Tratamento de Resíduos", empresa: "EcoGrid Brasil", municipio: "Goiânia", estado: "GO", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [9, 8], requisitos: [["Organização", 40], ["Eficiência Energética", 30], ["Resolução de Problemas", 30]] },
    { id: 23, titulo: "Especialista em Agricultura Urbana", empresa: "Raiz Circular", municipio: "Curitiba", estado: "PR", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [13, 9], requisitos: [["Organização", 50], ["Comunicação", 30], ["Resolução de Problemas", 20]] },
    { id: 24, titulo: "Analista de Eficiência Hídrica", empresa: "Solaris Engenharia", municipio: "Recife", estado: "PE", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [2, 9], requisitos: [["Eficiência Energética", 50], ["Análise de Dados", 30], ["Organização", 20]] },
    { id: 25, titulo: "Coordenador de Projetos ESG", empresa: "Nexo Tecnologia & Sustentabilidade", municipio: "Rio de Janeiro", estado: "RJ", modalidade: "híbrido", status: "ativa", trilhasRelacionadas: [6, 14], requisitos: [["Organização", 40], ["Comunicação", 40], ["Análise de Dados", 20]] },
    { id: 26, titulo: "Técnico em Manutenção de Painéis Solares", empresa: "Solaris Engenharia", municipio: "Canoas", estado: "RS", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [4, 2], requisitos: [["Energia Solar", 60], ["Eficiência Energética", 20], ["Resolução de Problemas", 20]] },
    { id: 27, titulo: "Assistente de Comunicação de Impacto", empresa: "VerdeData Analytics", municipio: "Brasília", estado: "DF", modalidade: "remoto", status: "ativa", trilhasRelacionadas: [10, 3], requisitos: [["Comunicação", 60], ["Organização", 20], ["Análise de Dados", 20]] },
    { id: 28, titulo: "Analista de Dados de Energia", empresa: "EcoGrid Brasil", municipio: "Campinas", estado: "SP", modalidade: "remoto", status: "ativa", trilhasRelacionadas: [5, 7], requisitos: [["Análise de Dados", 50], ["Automação", 30], ["Eficiência Energética", 20]] },
    { id: 29, titulo: "Supervisor de Coleta Seletiva", empresa: "Raiz Circular", municipio: "Esteio", estado: "RS", modalidade: "presencial", status: "ativa", trilhasRelacionadas: [8, 9], requisitos: [["Organização", 50], ["Resolução de Problemas", 30], ["Comunicação", 20]] }
  ],
  trilhas: [
    { id: 1, titulo: "Tecnologia para um Futuro Sustentável", area: "Tech & Dados", duracaoHoras: 4, xp: 85, competencia: "Análise de Dados", youtube: "https://www.youtube.com/results?search_query=Tecnologia+para+um+Futuro+Sustent%C3%A1vel+sustentabilidade+aula", desafioId: 101 },
    { id: 2, titulo: "Eficiência Energética & Solar", area: "Economia Verde", duracaoHoras: 2, xp: 25, competencia: "Eficiência Energética", youtube: "https://www.youtube.com/results?search_query=Efici%C3%AAncia+Energ%C3%A9tica+%26+Solar+sustentabilidade+aula", desafioId: 102 },
    { id: 3, titulo: "Comunicação e Resolução de Problemas", area: "Operações Sustentáveis", duracaoHoras: 3, xp: 35, competencia: "Comunicação", youtube: "https://www.youtube.com/results?search_query=Comunica%C3%A7%C3%A3o+e+Resolu%C3%A7%C3%A3o+de+Problemas+sustentabilidade+aula", desafioId: 103 },
    { id: 4, titulo: "Energia Solar na Prática", area: "Economia Verde", duracaoHoras: 3, xp: 50, competencia: "Energia Solar", youtube: "https://www.youtube.com/results?search_query=Energia+Solar+na+Pr%C3%A1tica+sustentabilidade+aula", desafioId: 104 },
    { id: 5, titulo: "Dados e Automação Sustentável", area: "Tech & Dados", duracaoHoras: 4, xp: 60, competencia: "Automação", youtube: "https://www.youtube.com/results?search_query=Dados+e+Automa%C3%A7%C3%A3o+Sustent%C3%A1vel+sustentabilidade+aula", desafioId: 105 },
    { id: 6, titulo: "Indicadores ESG e Relatórios", area: "Tech & Dados", duracaoHoras: 3, xp: 50, competencia: "Análise de Dados", youtube: "https://www.youtube.com/results?search_query=Indicadores+ESG+e+Relat%C3%B3rios+sustentabilidade+aula", desafioId: 106 },
    { id: 7, titulo: "Smart Grids e Automação", area: "Economia Verde", duracaoHoras: 4, xp: 65, competencia: "Automação", youtube: "https://www.youtube.com/results?search_query=Smart+Grids+e+Automa%C3%A7%C3%A3o+sustentabilidade+aula", desafioId: 107 },
    { id: 8, titulo: "Economia Circular e Logística Reversa", area: "Operações Sustentáveis", duracaoHoras: 3, xp: 45, competencia: "Organização", youtube: "https://www.youtube.com/results?search_query=Economia+Circular+e+Log%C3%ADstica+Reversa+sustentabilidade+aula", desafioId: 108 },
    { id: 9, titulo: "Gestão de Resíduos e Impacto Local", area: "Operações Sustentáveis", duracaoHoras: 2, xp: 35, competencia: "Organização", youtube: "https://www.youtube.com/results?search_query=Gest%C3%A3o+de+Res%C3%ADduos+e+Impacto+Local+sustentabilidade+aula", desafioId: 109 },
    { id: 10, titulo: "Carreira Verde e Comunicação Profissional", area: "Operações Sustentáveis", duracaoHoras: 2, xp: 30, competencia: "Comunicação", youtube: "https://www.youtube.com/results?search_query=Carreira+Verde+e+Comunica%C3%A7%C3%A3o+Profissional+sustentabilidade+aula", desafioId: 110 },
    { id: 11, titulo: "Energia Eólica e Renováveis", area: "Economia Verde", duracaoHoras: 3, xp: 55, competencia: "Energia Solar", youtube: "https://www.youtube.com/results?search_query=Energia+E%C3%B3lica+e+Renov%C3%A1veis+sustentabilidade+aula", desafioId: 111 },
    { id: 12, titulo: "Mobilidade Sustentável e Cidades Verdes", area: "Operações Sustentáveis", duracaoHoras: 3, xp: 45, competencia: "Resolução de Problemas", youtube: "https://www.youtube.com/results?search_query=Mobilidade+Sustent%C3%A1vel+e+Cidades+Verdes+sustentabilidade+aula", desafioId: 112 },
    { id: 13, titulo: "Agricultura Urbana e Alimentos Sustentáveis", area: "Economia Verde", duracaoHoras: 2, xp: 40, competencia: "Organização", youtube: "https://www.youtube.com/results?search_query=Agricultura+Urbana+e+Alimentos+Sustent%C3%A1veis+sustentabilidade+aula", desafioId: 113 },
    { id: 14, titulo: "Governança, Ética e Impacto Social", area: "Operações Sustentáveis", duracaoHoras: 2, xp: 35, competencia: "Comunicação", youtube: "https://www.youtube.com/results?search_query=Governan%C3%A7a%2C+%C3%89tica+e+Impacto+Social+sustentabilidade+aula", desafioId: 114 }
  ]
};

const DESAFIO_DETALHE = {
  101: {
    categoria: "Verde / ESG",
    duracao: "30 min",
    nivel: "Nível 1 · Básico",
    competencia: "Eficiência Energética",
    objetivo: "Analisar o consumo de energia de um prédio comercial e propor melhorias com energia solar e cálculo de economia.",
    passos: [
      "Levante o consumo mensal em kWh dos últimos 3 meses.",
      "Identifique os 3 maiores consumidores (climatização, iluminação, equipamentos).",
      "Proponha 3 melhorias práticas com estimativa de economia mensal em R$ e kWh."
    ]
  },
  102: {
    categoria: "Verde / ESG",
    duracao: "45 min",
    nivel: "Nível 2 · Intermediário",
    competencia: "Comunicação · Organização",
    objetivo: "Analise um comércio local e proponha três ações para reduzir seu impacto ambiental com indicadores.",
    passos: [
      "Mapeie 5 impactos: energia, água, resíduos, transporte e embalagens.",
      "Defina 3 indicadores mensuráveis (kWh/mês, litros/mês e kg de resíduo/mês).",
      "Escreva 3 ações práticas com prazo e responsável."
    ]
  },
  103: {
    categoria: "Técnica · Dados",
    duracao: "60 min",
    nivel: "Nível 3 · Avançado",
    competencia: "Análise de Dados",
    objetivo: "Criar um painel de indicadores ESG com dados de exemplo usando planilha ou Python/Pandas.",
    passos: [
      "Organize a série histórica de 12 meses de consumo, água e resíduos.",
      "Calcule média mensal, pico e variação percentual.",
      "Publique o painel com 3 gráficos e 3 conclusões objetivas."
    ]
  }
};

const VAGA_DETALHE = {
  "10": { descricao: "Atuação como Técnico em Eficiência Energética & Solar na Nexo Tecnologia & Sustentabilidade, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Eficiência Energética", "Energia Solar", "Resolução de Problemas"], requisitos: [["Eficiência Energética", 50], ["Energia Solar", 30], ["Resolução de Problemas", 20]] },
  "11": { descricao: "Atuação como Assistente de Dados & Sustentabilidade na Raiz Circular, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Análise de Dados", "Automação", "Organização"], requisitos: [["Análise de Dados", 50], ["Automação", 30], ["Organização", 20]] },
  "12": { descricao: "Atuação como Analista Júnior de Indicadores ESG na EcoGrid Brasil, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Análise de Dados", "Organização", "Comunicação"], requisitos: [["Análise de Dados", 40], ["Organização", 30], ["Comunicação", 30]] },
  "13": { descricao: "Atuação como Técnico em Automação e Smart Grids na Solaris Engenharia, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Automação", "Eficiência Energética", "Resolução de Problemas"], requisitos: [["Automação", 50], ["Eficiência Energética", 30], ["Resolução de Problemas", 20]] },
  "14": { descricao: "Atuação como Especialista em Economia Circular na VerdeData Analytics, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Comunicação", "Resolução de Problemas"], requisitos: [["Organização", 40], ["Comunicação", 30], ["Resolução de Problemas", 30]] },
  "15": { descricao: "Atuação como Coordenador de Logística Reversa na EcoGrid Brasil, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Resolução de Problemas", "Comunicação"], requisitos: [["Organização", 40], ["Resolução de Problemas", 40], ["Comunicação", 20]] },
  "16": { descricao: "Atuação como Analista de Inventário de Carbono na EcoGrid Brasil, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Análise de Dados", "Organização", "Comunicação"], requisitos: [["Análise de Dados", 50], ["Organização", 30], ["Comunicação", 20]] },
  "17": { descricao: "Atuação como Desenvolvedor Back-end GreenTech na VerdeData Analytics, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Automação", "Análise de Dados", "Resolução de Problemas"], requisitos: [["Automação", 40], ["Análise de Dados", 40], ["Resolução de Problemas", 20]] },
  "18": { descricao: "Atuação como Técnico em Energia Eólica na Solaris Engenharia, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Energia Solar", "Eficiência Energética", "Resolução de Problemas"], requisitos: [["Energia Solar", 40], ["Eficiência Energética", 40], ["Resolução de Problemas", 20]] },
  "19": { descricao: "Atuação como Assistente de Mobilidade Sustentável na Nexo Tecnologia & Sustentabilidade, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Resolução de Problemas", "Organização", "Comunicação"], requisitos: [["Resolução de Problemas", 40], ["Organização", 30], ["Comunicação", 30]] },
  "20": { descricao: "Atuação como Educador Ambiental Comunitário na Raiz Circular, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Comunicação", "Organização", "Resolução de Problemas"], requisitos: [["Comunicação", 50], ["Organização", 30], ["Resolução de Problemas", 20]] },
  "21": { descricao: "Atuação como Analista de Compras Sustentáveis na VerdeData Analytics, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Análise de Dados", "Comunicação"], requisitos: [["Organização", 40], ["Análise de Dados", 30], ["Comunicação", 30]] },
  "22": { descricao: "Atuação como Técnico em Tratamento de Resíduos na EcoGrid Brasil, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Eficiência Energética", "Resolução de Problemas"], requisitos: [["Organização", 40], ["Eficiência Energética", 30], ["Resolução de Problemas", 30]] },
  "23": { descricao: "Atuação como Especialista em Agricultura Urbana na Raiz Circular, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Comunicação", "Resolução de Problemas"], requisitos: [["Organização", 50], ["Comunicação", 30], ["Resolução de Problemas", 20]] },
  "24": { descricao: "Atuação como Analista de Eficiência Hídrica na Solaris Engenharia, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Eficiência Energética", "Análise de Dados", "Organização"], requisitos: [["Eficiência Energética", 50], ["Análise de Dados", 30], ["Organização", 20]] },
  "25": { descricao: "Atuação como Coordenador de Projetos ESG na Nexo Tecnologia & Sustentabilidade, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Comunicação", "Análise de Dados"], requisitos: [["Organização", 40], ["Comunicação", 40], ["Análise de Dados", 20]] },
  "26": { descricao: "Atuação como Técnico em Manutenção de Painéis Solares na Solaris Engenharia, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Energia Solar", "Eficiência Energética", "Resolução de Problemas"], requisitos: [["Energia Solar", 60], ["Eficiência Energética", 20], ["Resolução de Problemas", 20]] },
  "27": { descricao: "Atuação como Assistente de Comunicação de Impacto na VerdeData Analytics, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Comunicação", "Organização", "Análise de Dados"], requisitos: [["Comunicação", 60], ["Organização", 20], ["Análise de Dados", 20]] },
  "28": { descricao: "Atuação como Analista de Dados de Energia na EcoGrid Brasil, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Análise de Dados", "Automação", "Eficiência Energética"], requisitos: [["Análise de Dados", 50], ["Automação", 30], ["Eficiência Energética", 20]] },
  "29": { descricao: "Atuação como Supervisor de Coleta Seletiva na Raiz Circular, com triagem inicial às cegas por competências validadas e trilhas relacionadas.", tags: ["Organização", "Resolução de Problemas", "Comunicação"], requisitos: [["Organização", 50], ["Resolução de Problemas", 30], ["Comunicação", 20]] }
};

let DATA = JSON.parse(JSON.stringify(FALLBACK));
let apiOnline = false;
let modoDemonstracao = false;

let sessaoAtual = null;
let emailCadastroCodigo = "";

function tokenAtual() {
  return sessaoAtual && sessaoAtual.token ? sessaoAtual.token : null;
}

function papelParaTela(papel) {
  const p = (papel || "").toUpperCase();
  if (p === "RECRUTADOR") return "recrutador";
  if (p === "ADMIN") return "admin";
  return "talento";
}

async function apiFetch(caminho, opcoes = {}) {
  const headers = Object.assign({ "Content-Type": "application/json" }, opcoes.headers || {});
  const token = tokenAtual();
  if (token) headers.Authorization = "Bearer " + token;
  const resp = await fetch(API + caminho, Object.assign({}, opcoes, { headers }));
  if (resp.status === 401) {
    mostrarToast("Sessão expirada. Entre novamente.");
    fazerLogout();
    throw new Error("401");
  }
  return resp;
}

async function entrarComConta(identificador, senha) {
  const resp = await fetch(API + "/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ identificador, senha })
  });
  const dados = await resp.json().catch(() => ({}));
  if (!resp.ok) throw new Error(dados.erro || dados.message || "E-mail, CPF ou senha inválidos.");
  return dados;
}

async function cadastrarTalentoNoServidor(nome, email, codigoEmail, cpf, senha, municipio, aceiteTermos, aceiteMarketing) {
  const resp = await fetch(API + "/api/auth/cadastro", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nome, email, codigoEmail, cpf, senha, municipio, aceiteTermos, aceiteMarketing })
  });
  const dados = await resp.json().catch(() => ({}));
  if (!resp.ok) throw new Error(dados.erro || dados.message || "Não foi possível criar a conta.");
  return dados;
}

function mostrarCodigoDemo(elementId, dados) {
  const aviso = document.getElementById(elementId);
  if (!aviso) return;
  if (dados && dados.codigoDemo) {
    aviso.textContent = `Código de teste local: ${dados.codigoDemo}`;
    aviso.classList.remove("hidden");
  } else {
    aviso.textContent = "";
    aviso.classList.add("hidden");
  }
}

function abrirSessaoComResposta(dados) {
  if (!modoDemonstracao) {
    entrevistas = [];
    submissoesHistorico = [];
    CANDIDATURAS_RECEBIDAS = [];
    FILA_ENTREGAS = [];
    for (const chave of Object.keys(CONTATOS_REAIS)) delete CONTATOS_REAIS[chave];
    try {
      localStorage.removeItem("vhs-entrevistas");
      localStorage.removeItem("vhs-submissoes");
    } catch (_) {}
  }
  for (const chave of Object.keys(PERFIL_PROPRIO)) delete PERFIL_PROPRIO[chave];
  MINHAS_CANDIDATURAS = [];
  sessaoAtual = {
    estado: dados.estado || "RS",
    fotoUrl: dados.fotoUrl || "",
    usuario: dados.email,
    usuarioId: dados.usuarioId,
    role: papelParaTela(dados.papel),
    papel: dados.papel,
    token: dados.accessToken,
    talentoId: dados.talentoId || null,
    recrutadorId: dados.recrutadorId || null,
    nomeExibicao: dados.nomeExibicao || dados.email,
    nome: dados.nome || "",
    municipio: dados.municipio || "",
    codigo: dados.codigo || "",
    trocarSenha: !!dados.trocarSenha
  };
  try {
    sessionStorage.setItem("vhs_sessao", JSON.stringify(sessaoAtual));
  } catch (_) {}
  aplicarEstadoSessaoNaUI();
  if (sessaoAtual.trocarSenha) {
    abrirModalTrocarSenha();
    return;
  }
  carregarMinhasCandidaturas();
  carregarCatalogoApi();
  if (sessaoAtual.role === "recrutador") {
    navegar("recrutador");
    carregarRankingDaApi().then(() => renderRanking());
    carregarCandidaturasRecebidas();
    mostrarToast("Login como Recrutador · telas do talento isoladas nesta sessão.");
  } else if (sessaoAtual.role === "admin") {
    navegar("admin");
    mostrarToast("Login como Administrador · você cria e gerencia os acessos de recrutador.");
  } else {
    if (sessaoAtual.codigo) talentoAtivoCodigo = sessaoAtual.codigo;
    carregarPerfilDoTalentoLogado().then(() => {
      popularSeletorTalentosPorEstado(estadoSelecionadoTalento);
      renderTudo();
      carregarMinhasEntregas();
    });
    navegar("talento");
  }
}

const PERFIL_PROPRIO = {};
let fotoPerfilEscolhida = null;
const CONTATOS_REAIS = {};

function perfilDoTalentoLogado() {
  if (!sessaoAtual || sessaoAtual.role !== "talento") return null;
  return PERFIL_PROPRIO;
}

function alternarMenuMobile() {
  const nav = document.getElementById("nav-principal");
  if (!nav) return;
  const aberto = nav.classList.toggle("nav-mobile-aberta");
  const botao = document.getElementById("btn-menu-mobile");
  botao?.setAttribute("aria-expanded", String(aberto));
  botao?.setAttribute("aria-label", aberto ? "Fechar menu" : "Abrir menu");
}

function aplicarFotoNoAvatar() {
  const avatar = document.getElementById("header-avatar");
  if (!avatar) return;
  const inicial = sessaoAtual && sessaoAtual.nome ? sessaoAtual.nome.trim().charAt(0).toUpperCase() : "T";
  const limparFoto = (texto) => {
    avatar.dataset.fotoUrl = "";
    avatar.style.background = "";
    avatar.style.backgroundImage = "none";
    avatar.style.backgroundSize = "";
    avatar.style.backgroundPosition = "";
    avatar.classList.remove("com-foto");
    avatar.textContent = texto;
  };
  if (!sessaoAtual || sessaoAtual.role !== "talento") {
    limparFoto(sessaoAtual && sessaoAtual.role === "admin" ? "A" : sessaoAtual && sessaoAtual.role === "recrutador" ? "R" : "");
    return;
  }
  const foto = (PERFIL_PROPRIO && PERFIL_PROPRIO.fotoUrl) || (sessaoAtual && sessaoAtual.fotoUrl) || "";
  if (!foto) return limparFoto(inicial);
  avatar.dataset.fotoUrl = foto;
  avatar.style.backgroundImage = "none";
  avatar.classList.remove("com-foto");
  avatar.textContent = inicial;
  const imagem = new Image();
  imagem.onload = () => {
    if (avatar.dataset.fotoUrl !== foto) return;
    avatar.textContent = "";
    avatar.classList.add("com-foto");
    avatar.style.backgroundImage = `url("${foto}")`;
    avatar.style.backgroundSize = "cover";
    avatar.style.backgroundPosition = "center";
  };
  imagem.onerror = () => {
    if (avatar.dataset.fotoUrl === foto) limparFoto(inicial);
  };
  imagem.src = foto;
}

async function carregarPerfilDoTalentoLogado() {
  if (!sessaoAtual || sessaoAtual.role !== "talento") return;
  Object.assign(PERFIL_PROPRIO, {
    codigo: sessaoAtual.codigo || sessaoAtual.nomeExibicao,
    nome: sessaoAtual.nome || "",
    municipio: sessaoAtual.municipio || "",
    estado: "RS",
    xp: 0,
    competencias: [],
    trilhasConcluidas: [],
    novo: true
  });
  if (!apiOnline || !sessaoAtual.talentoId) return;
  try {
    const resp = await apiFetch("/api/talentos/" + sessaoAtual.talentoId);
    if (!resp.ok) {
      console.warn("perfil do talento:", resp.status, "para talentoId", sessaoAtual.talentoId);
      return;
    }
    const p = await resp.json();
    try { sessionStorage.setItem("vhs_perfil", JSON.stringify(p)); } catch (_) {}
    aplicarFotoNoAvatar();
    Object.assign(PERFIL_PROPRIO, {
      codigo: p.codigo || PERFIL_PROPRIO.codigo,
      nome: p.nome || PERFIL_PROPRIO.nome,
      municipio: p.municipio || PERFIL_PROPRIO.municipio,
      xp: typeof (p.xp ?? p.nivelXp) === "number" ? (p.xp ?? p.nivelXp) : 0,
      nivel: p.nivel || 1,
      trilhasConcluidas: Array.isArray(p.trilhasIds) ? p.trilhasIds : (p.trilhasConcluidas || []),
      desafiosEntregues: typeof p.desafiosEntregues === "number" ? p.desafiosEntregues : 0,
      desafiosAprovados: typeof p.desafiosAprovados === "number" ? p.desafiosAprovados : 0,
      competencias: (p.competencias || []).map((c) => ({
        nome: c.nome || c.nomeCompetencia,
        proficiencia: c.proficiencia || 0,
        categoria: c.categoria || "",
        validada: true
      })),
      novo: !!p.novo,
      curriculo: p.curriculo || PERFIL_PROPRIO.curriculo || {},
      email: p.email || sessaoAtual.usuario,
      cep: p.cep || "",
      logradouro: p.logradouro || "",
      numero: p.numero || "",
      complemento: p.complemento || "",
      bairro: p.bairro || "",
      estado: p.estado || PERFIL_PROPRIO.estado || "RS",
      telefone: p.telefone || "",
      dataNascimento: p.dataNascimento || "",
      genero: p.genero || "",
      disponibilidade: p.disponibilidade || "",
      areaProfissional: p.areaProfissional || "",
      fotoUrl: p.fotoUrl || "",
      statusModeracao: p.statusModeracao || "PENDENTE",
      motivoModeracao: p.motivoModeracao || ""
    });
  } catch (_) {}
}
const ROTAS_TALENTO = ["talento", "candidaturas-sec"];
const ROTAS_RECRUTADOR = ["recrutador"];
const ROTAS_ADMIN = ["admin", "admin-gestao"];

function carregarSessaoSalva() {
  try {
    const raw = sessionStorage.getItem("vhs_sessao");
    if (raw) {
      const parsed = JSON.parse(raw);
      if (parsed && (parsed.role === "talento" || parsed.role === "recrutador" || parsed.role === "admin")) {
        sessaoAtual = parsed;
      }
    }
  } catch (_) {}
  if (sessaoAtual && sessaoAtual.trocarSenha) {
    aplicarEstadoSessaoNaUI();
    abrirModalTrocarSenha();
    return;
  }
  if (sessaoAtual && sessaoAtual.role === "talento") {
    if (sessaoAtual.codigo) talentoAtivoCodigo = sessaoAtual.codigo;
    carregarPerfilDoTalentoLogado().then(() => {
      popularSeletorTalentosPorEstado(estadoSelecionadoTalento);
      renderTudo();
      carregarMinhasEntregas();
    });
    navegar("talento");
  } else if (sessaoAtual && sessaoAtual.role === "recrutador") {
    navegar("recrutador");
    atualizarSeletorVagasRanking();
    carregarRankingDaApi().then(() => renderRanking());
    carregarCandidaturasRecebidas();
  } else if (sessaoAtual && sessaoAtual.role === "admin") {
    navegar("admin");
  }
  aplicarEstadoSessaoNaUI();
}

function primeiroNome(completo) {
  const partes = String(completo || "").trim().split(/\s+/);
  const primeiro = partes[0] || "Talento";
  return primeiro.charAt(0).toUpperCase() + primeiro.slice(1).toLowerCase();
}

function aplicarEstadoSessaoNaUI() {
  const role = sessaoAtual ? sessaoAtual.role : null;

  document.querySelectorAll("#nav-principal button[data-role]").forEach((btn) => {
    const btnRole = btn.dataset.role;
    if (btnRole === "public") {
      btn.classList.remove("hidden");
    } else if (role && btnRole === role) {
      btn.classList.remove("hidden");
    } else {
      btn.classList.add("hidden");
    }
  });

  const btnLogin = document.getElementById("btn-abrir-login");
  const btnCadastro = document.getElementById("btn-abrir-cadastro");
  const badge = document.getElementById("user-session-badge");
  const avatar = document.getElementById("header-avatar");
  const nome = document.getElementById("header-nome");
  const sub = document.getElementById("header-sub");

  if (!role) {
    if (btnLogin) btnLogin.classList.remove("hidden");
    if (btnCadastro) btnCadastro.classList.remove("hidden");
    if (badge) badge.classList.add("hidden");
  } else if (role === "talento") {
    const ativo = obterTalentoAtivo();
    if (btnLogin) btnLogin.classList.add("hidden");
    if (btnCadastro) btnCadastro.classList.add("hidden");
    if (badge) badge.classList.remove("hidden");
    if (avatar) aplicarFotoNoAvatar();
    const nomeCompleto = (sessaoAtual && sessaoAtual.nome) || (ativo && ativo.nome) || "Talento";
    if (nome) {
      nome.textContent = primeiroNome(nomeCompleto);
      nome.title = nomeCompleto + ((ativo && ativo.codigo) ? " · " + ativo.codigo : "");
    }
    if (sub) {
      sub.textContent = (ativo && ativo.codigo) || "Talento";
    }
  } else if (role === "recrutador") {
    if (btnLogin) btnLogin.classList.add("hidden");
    if (btnCadastro) btnCadastro.classList.add("hidden");
    if (badge) badge.classList.remove("hidden");
    if (avatar) aplicarFotoNoAvatar();
    const empresa = (sessaoAtual && sessaoAtual.nomeExibicao) || "Recrutador";
    if (nome) {
      nome.textContent = empresa;
      nome.title = empresa;
    }
    if (sub) sub.textContent = "Recrutador";
  } else if (role === "admin") {
    if (btnLogin) btnLogin.classList.add("hidden");
    if (btnCadastro) btnCadastro.classList.add("hidden");
    if (badge) badge.classList.remove("hidden");
    if (avatar) aplicarFotoNoAvatar();
    if (nome) nome.textContent = "Admin";
    if (sub) sub.textContent = "Administrador";
  }
}

function abrirModalLogin() {
  const modal = document.getElementById("login-modal");
  const erro = document.getElementById("login-erro");
  const usuario = document.getElementById("login-usuario");
  const senha = document.getElementById("login-senha");
  if (erro) erro.classList.add("hidden");
  if (usuario) usuario.value = "";
  if (senha) senha.value = "";
  if (modal) modal.classList.remove("hidden");
}

function fecharModalLogin() {
  const modal = document.getElementById("login-modal");
  if (modal) modal.classList.add("hidden");
}

async function processarLogin(event) {
  event.preventDefault();
  const usuario = (document.getElementById("login-usuario")?.value || "").trim().toLowerCase();
  const senha = (document.getElementById("login-senha")?.value || "").trim();
  const erro = document.getElementById("login-erro");
  const botao = document.querySelector("#login-modal button[type=submit]");
  if (botao) botao.disabled = true;

  try {
    if (apiOnline) {
      let dados;
      try {
        dados = await entrarComConta(usuario, senha);
      } catch (e) {
        if (erro) {
          erro.textContent = e.message || "E-mail ou senha inválidos.";
          erro.classList.remove("hidden");
        }
        return;
      }
      fecharModalLogin();
      abrirSessaoComResposta(dados);
      return;
    }

    if (erro) {
      erro.textContent = "A API está indisponível. Não foi possível autenticar; tente novamente mais tarde.";
      erro.classList.remove("hidden");
    }
  } finally {
    if (botao) botao.disabled = false;
  }
}

function abrirModalCadastro() {
  fecharModalLogin();
  limparCodigoCadastro();
  const modal = document.getElementById("cadastro-modal");
  const erro = document.getElementById("cadastro-erro");
  if (erro) erro.classList.add("hidden");
  if (modal) modal.classList.remove("hidden");
}

function fecharModalCadastro() {
  limparCodigoCadastro();
  const modal = document.getElementById("cadastro-modal");
  if (modal) modal.classList.add("hidden");
}

function limparCodigoCadastro() {
  emailCadastroCodigo = "";
  const container = document.getElementById("cadastro-verificacao");
  const codigo = document.getElementById("cadastro-codigo-email");
  const botao = document.getElementById("cadastro-submit");
  const aviso = document.getElementById("cadastro-codigo-info");
  if (container) container.classList.add("hidden");
  if (codigo) {
    codigo.value = "";
    codigo.disabled = true;
  }
  if (botao) botao.textContent = "Enviar código e continuar";
  if (aviso) {
    aviso.textContent = "";
    aviso.classList.add("hidden");
  }
}

async function solicitarCodigoCadastro() {
  const email = (document.getElementById("cadastro-email")?.value || "").trim().toLowerCase();
  const erro = document.getElementById("cadastro-erro");
  if (!email) {
    if (erro) {
      erro.textContent = "Informe seu e-mail antes de solicitar o código.";
      erro.classList.remove("hidden");
    }
    return false;
  }
  try {
    const resp = await fetch(API + "/api/auth/cadastro/codigo", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email })
    });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(dados.message || dados.erro || "Não foi possível enviar o código.");
    emailCadastroCodigo = email;
    const container = document.getElementById("cadastro-verificacao");
    const codigo = document.getElementById("cadastro-codigo-email");
    const botao = document.getElementById("cadastro-submit");
    const aviso = document.getElementById("cadastro-codigo-info");
    if (container) container.classList.remove("hidden");
    if (codigo) {
      codigo.value = "";
      codigo.disabled = false;
      codigo.focus();
    }
    if (botao) botao.textContent = "Criar conta de talento";
    mostrarCodigoDemo("cadastro-codigo-demo", dados);
    if (aviso) {
      aviso.textContent = dados.mensagem || "Se o e-mail puder receber o código, você receberá uma mensagem válida por 10 minutos.";
      aviso.classList.remove("hidden");
    }
    if (erro) erro.classList.add("hidden");
    return true;
  } catch (e) {
    if (erro) {
      erro.textContent = e.message || "Não foi possível enviar o código.";
      erro.classList.remove("hidden");
    }
    return false;
  }
}

function validarCPF(valor) {
  const cpf = String(valor || "").replace(/\D/g, "");
  if (!/^\d{11}$/.test(cpf) || /^(\d)\1{10}$/.test(cpf)) return false;
  const calcular = (base) => {
    let soma = 0;
    for (let i = 0; i < base.length; i++) soma += Number(base[i]) * (base.length + 1 - i);
    const resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  };
  return calcular(cpf.slice(0, 9)) === Number(cpf[9])
    && calcular(cpf.slice(0, 10)) === Number(cpf[10]);
}

function mascararCPF(campo) {
  const digitos = String(campo.value || "").replace(/\D/g, "").slice(0, 11);
  campo.value = digitos
    .replace(/^(\d{3})(\d)/, "$1.$2")
    .replace(/^(\d{3})\.(\d{3})(\d)/, "$1.$2.$3")
    .replace(/^(\d{3})\.(\d{3})\.(\d{3})(\d{1,2})$/, "$1.$2.$3-$4");
}

async function processarCadastro(event) {
  event.preventDefault();
  const nome = (document.getElementById("cadastro-nome")?.value || "").trim();
  const email = (document.getElementById("cadastro-email")?.value || "").trim().toLowerCase();
  const cpf = (document.getElementById("cadastro-cpf")?.value || "").trim();
  const senha = (document.getElementById("cadastro-senha")?.value || "").trim();
  const municipio = (document.getElementById("cadastro-municipio")?.value || "").trim();
  const aceiteTermos = !!document.getElementById("cadastro-aceite-termos")?.checked;
  const aceiteMarketing = !!document.getElementById("cadastro-aceite-marketing")?.checked;
  const erro = document.getElementById("cadastro-erro");

  const mostrarErro = (msg) => {
    if (erro) {
      erro.textContent = msg;
      erro.classList.remove("hidden");
    }
  };

  if (!nome || !email || !municipio) return mostrarErro("Preencha nome, e-mail e cidade.");
  if (!validarCPF(cpf)) return mostrarErro("Informe um CPF válido.");
  if (senha.length < 8) return mostrarErro("A senha precisa ter pelo menos 8 caracteres.");
  if (!aceiteTermos) return mostrarErro("Para criar a conta é preciso aceitar os Termos de Uso e a Política de Privacidade.");
  if (!apiOnline) {
    return mostrarErro("Cadastro precisa da API online. Rode testar.bat ou o back Java e tente de novo.");
  }

  try {
    if (emailCadastroCodigo !== email) {
      await solicitarCodigoCadastro();
      return;
    }
    const codigoEmail = (document.getElementById("cadastro-codigo-email")?.value || "").trim();
    if (!/^\d{6}$/.test(codigoEmail)) return mostrarErro("Informe o código de 6 dígitos enviado por e-mail.");
    const dados = await cadastrarTalentoNoServidor(nome, email, codigoEmail, cpf, senha, municipio, aceiteTermos, aceiteMarketing);
    fecharModalCadastro();
    abrirSessaoComResposta(dados);
    mostrarToast("Conta de talento criada. Você já pode acessar trilhas, desafios e vagas.");
  } catch (e) {
    mostrarErro(e.message || "Não foi possível criar a conta.");
  }
}

function abrirModalTrocarSenha() {
  const modal = document.getElementById("senha-modal");
  const erro = document.getElementById("senha-erro");
  const obrigatoria = !!(sessaoAtual && sessaoAtual.trocarSenha);
  const etiqueta = document.getElementById("senha-modal-etiqueta");
  const titulo = document.getElementById("senha-modal-titulo");
  const descricao = document.getElementById("senha-modal-descricao");
  const labelAtual = document.getElementById("senha-atual-label");
  const cancelar = document.getElementById("senha-cancelar");
  if (erro) erro.classList.add("hidden");
  if (etiqueta) etiqueta.textContent = obrigatoria ? "PRIMEIRO ACESSO" : "SEGURANÇA DA CONTA";
  if (titulo) titulo.textContent = obrigatoria ? "Defina sua senha" : "Alterar senha";
  if (descricao) descricao.textContent = obrigatoria
    ? "Sua conta foi criada com senha temporária. Escolha uma senha só sua para continuar."
    : "Informe sua senha atual e escolha uma nova senha.";
  if (labelAtual) labelAtual.textContent = obrigatoria ? "Senha temporária" : "Senha atual";
  if (cancelar) cancelar.classList.toggle("hidden", obrigatoria);
  ["senha-atual", "senha-nova", "senha-codigo"].forEach((id) => {
    const campo = document.getElementById(id);
    if (campo) campo.value = "";
  });
  const codigoInfo = document.getElementById("senha-codigo-info");
  if (codigoInfo) {
    codigoInfo.textContent = "";
    codigoInfo.classList.add("hidden");
  }
  mostrarCodigoDemo("senha-codigo-demo", null);
  if (modal) modal.classList.remove("hidden");
}

function fecharModalTrocarSenha() {
  if (sessaoAtual && sessaoAtual.trocarSenha) return;
  const modal = document.getElementById("senha-modal");
  if (modal) modal.classList.add("hidden");
}

async function solicitarCodigoTrocaSenha() {
  const info = document.getElementById("senha-codigo-info");
  try {
    const resp = await apiFetch("/api/auth/trocar-senha/codigo", { method: "POST" });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(dados.message || dados.erro || "Não foi possível enviar o código.");
    if (info) {
      info.textContent = dados.mensagem || "Se o e-mail puder receber o código, enviaremos uma mensagem válida por 10 minutos.";
      info.classList.remove("hidden");
    }
    const codigo = document.getElementById("senha-codigo");
    if (codigo) codigo.value = "";
    mostrarCodigoDemo("senha-codigo-demo", dados);
  } catch (e) {
    if (info) {
      info.textContent = e.message === "401" ? "Sua sessão expirou. Entre novamente." : (e.message || "Não foi possível enviar o código.");
      info.classList.remove("hidden");
    }
  }
}

async function processarTrocaSenha(event) {
  event.preventDefault();
  const atual = (document.getElementById("senha-atual")?.value || "").trim();
  const nova = (document.getElementById("senha-nova")?.value || "").trim();
  const codigo = (document.getElementById("senha-codigo")?.value || "").trim();
  const erro = document.getElementById("senha-erro");
  const mostrarErro = (msg) => {
    if (erro) {
      erro.textContent = msg;
      erro.classList.remove("hidden");
    }
  };
  if (nova.length < 8) return mostrarErro("A nova senha precisa ter pelo menos 8 caracteres.");
  if (!/^\d{6}$/.test(codigo)) return mostrarErro("Informe o código de 6 dígitos enviado por e-mail.");
  try {
    const resp = await apiFetch("/api/auth/trocar-senha", {
      method: "POST",
      body: JSON.stringify({ senhaAtual: atual, novaSenha: nova, codigo })
    });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) return mostrarErro(dados.erro || dados.message || "Não foi possível trocar a senha.");
    const modal = document.getElementById("senha-modal");
    if (modal) modal.classList.add("hidden");
    abrirSessaoComResposta(dados);
    mostrarToast("Senha alterada. Bem-vindo(a) à VerdeHubSkills.");
  } catch (e) {
    mostrarErro(e.message === "401"
      ? "Sua sessão expirou. Entre novamente para trocar a senha."
      : "Não foi possível conectar à API. Verifique a conexão e tente novamente.");
  }
}

function alternarSenha(id, botao) {
  const campo = document.getElementById(id);
  if (!campo) return;
  const mostrando = campo.type === "text";
  campo.type = mostrando ? "password" : "text";
  if (botao) {
    botao.textContent = mostrando ? "👁" : "🙈";
    botao.setAttribute("aria-pressed", String(!mostrando));
    botao.setAttribute("aria-label", mostrando ? "Mostrar a senha" : "Ocultar a senha");
    botao.setAttribute("title", mostrando ? "Mostrar a senha" : "Ocultar a senha");
  }
}

function fazerLogout() {
  if (sessaoAtual && apiOnline) {
    apiFetch("/api/auth/logout", { method: "POST" }).catch(() => {});
  }
  sessaoAtual = null;
  entrevistas = [];
  submissoesHistorico = [];
  CANDIDATURAS_RECEBIDAS = [];
  FILA_ENTREGAS = [];
  MINHAS_CANDIDATURAS = [];
  for (const chave of Object.keys(CONTATOS_REAIS)) delete CONTATOS_REAIS[chave];
  try { localStorage.removeItem("vhs-entrevistas"); } catch (_) {}
  if (!modoDemonstracao) {
    try { localStorage.removeItem("vhs-submissoes"); } catch (_) {}
  }
  try { sessionStorage.removeItem("vhs_perfil"); } catch (_) {}
  for (const k of Object.keys(PERFIL_PROPRIO)) delete PERFIL_PROPRIO[k];
  const caixaNovo = document.getElementById("boas-vindas-novo");
  if (caixaNovo) caixaNovo.classList.add("hidden");
  try {
    sessionStorage.removeItem("vhs_sessao");
  } catch (_) {}
  aplicarEstadoSessaoNaUI();
  navegar("landing");
  renderTudo();
  mostrarToast("Sessão encerrada com segurança.");
}

let talentoAtivoCodigo = "TALENTO-#087";

const ESTADOS_DISPONIVEIS = ["RS", "SP", "RJ", "PR", "PE"];
const CIDADES_POR_ESTADO = {
  RS: ["Porto Alegre", "Canoas", "Esteio", "Caxias do Sul"],
  SP: ["São Paulo", "Campinas", "Santos", "São José dos Campos"],
  RJ: ["Rio de Janeiro", "Niterói", "Duque de Caxias", "Volta Redonda"],
  PR: ["Curitiba", "Londrina", "Maringá", "Ponta Grossa"],
  PE: ["Recife", "Olinda", "Caruaru", "Petrolina"]
};
let estadoSelecionadoTalento = "TODOS";

function popularSeletorTalentosPorEstado(estadoFiltro = estadoSelecionadoTalento) {
  const select = document.getElementById("seletor-talento-demo");
  if (!select) return;
  if (sessaoAtual) {
    select.classList.add("hidden");
    select.innerHTML = "";
    const seletorUf = document.getElementById("seletor-estado-talento");
    if (seletorUf) seletorUf.classList.add("hidden");
    return;
  }
  const logado = sessaoAtual && sessaoAtual.role === "talento";
  select.classList.toggle("hidden", !!logado);
  const seletorEstado = document.getElementById("seletor-estado-talento");
  if (seletorEstado) seletorEstado.classList.toggle("hidden", !!logado);
  if (logado) return;

  const ufs = estadoFiltro === "TODOS" ? ESTADOS_DISPONIVEIS : [estadoFiltro];
  let htmlOpt = "";
  ufs.forEach((uf) => {
    const grupo = DATA.talentos.filter((t) => (t.estado || "RS") === uf);
    htmlOpt += `<optgroup label="${uf} (${grupo.length} talentos)">`;
    grupo.forEach((t) => {
      const m = fmtPct(calcularMatch(t));
      const sel = t.codigo === talentoAtivoCodigo ? "selected" : "";
      htmlOpt += `<option value="${t.codigo}" ${sel}>${t.codigo} · ${t.municipio}, ${uf} (${m}%)</option>`;
    });
    htmlOpt += `</optgroup>`;
  });
  select.innerHTML = htmlOpt;
}

function mudarEstadoTalento(novoEstado) {
  estadoSelecionadoTalento = novoEstado;
  const ativo = obterTalentoAtivo();
  if (novoEstado !== "TODOS" && ativo) {
    ativo.estado = novoEstado;
    ativo.municipio = CIDADES_POR_ESTADO[novoEstado][0];

  }
  popularSeletorTalentosPorEstado(novoEstado);
  renderTudo();
  carregarCatalogoApi();
  carregarSessaoSalva();
  mostrarToast(
    novoEstado === "TODOS"
      ? "Exibindo talentos de todos os estados."
      : `Estado alterado para ${novoEstado} (${ativo ? ativo.municipio : ""}).`
  );
}

let desafioSelecionadoId = 102;
let vagaRankingId = 10;
let ESTATISTICAS = { talentos: 0, vagas: 0, trilhas: 0 };
let MINHAS_CANDIDATURAS = [];

let entrevistas = JSON.parse(localStorage.getItem("vhs-entrevistas") || "[]");
function salvarEstado() {
  if (!modoDemonstracao) return;
  localStorage.setItem("vhs-entrevistas", JSON.stringify(entrevistas));
  localStorage.setItem("vhs-submissoes", JSON.stringify(submissoesHistorico));
}

let submissoesHistorico = [
  { desafioId: 101, titulo: "Auditoria Básica de Consumo Solar", url: "https://github.com/talento/desafio-solar", resumo: "Consumo de 3 meses levantado em kWh, 3 maiores consumidores identificados e melhorias com economia estimada.", codigo: "TALENTO-#087", trilhaId: 2, status: "Aprovado", xp: 25, scoreIA: 92, feedbackIA: "Critérios atendidos com métricas claras.", fonteIA: "Gemini" },
  { desafioId: 102, titulo: "Mapeie o impacto ambiental", url: "https://github.com/talento/impacto-esg", resumo: "Impactos mapeados, indicadores definidos, ações com prazo e responsável.", codigo: "TALENTO-#087", trilhaId: 1, status: "Pré-validado por IA", xp: 35, scoreIA: 85, feedbackIA: "Bom diagnóstico; detalhar ações por impacto.", fonteIA: "Gemini" }
];

try {
  const salvas = JSON.parse(localStorage.getItem("vhs-submissoes") || "null");
  if (Array.isArray(salvas) && salvas.length) submissoesHistorico = salvas;
} catch (_) {}

async function carregarMinhasEntregas() {
  if (!sessaoAtual || sessaoAtual.role !== "talento" || !apiOnline) return;
  try {
    const resp = await apiFetch("/api/validacao/minhas-entregas");
    if (!resp.ok) return;
    const lista = await resp.json();
    if (!Array.isArray(lista)) return;
    lista.forEach((e) => {
      const id = Number(e.desafioId ?? e.desafio_id ?? e.id);
      if (!id) return;
      const existe = submissoesHistorico.find((x) => Number(x.submissaoId) === Number(e.id))
        || submissoesHistorico.find((x) => Number(x.desafioId) === id
          && x.codigo === sessaoAtual.codigo);
      const status = String(e.status || "PENDENTE").toUpperCase();
      const rotuloStatus = status === "APROVADO" ? "Aprovado"
        : status === "REPROVADO" ? "Reprovado" : "Pendente";
      const desafio = DATA.desafios.find((x) => Number(x.id) === id);
      const xpDaResposta = Number(e.xpGanho ?? e.xp ?? 0);
      const xp = status === "APROVADO"
        ? (xpDaResposta > 0 ? xpDaResposta : Number(desafio?.xpRecompensa || 0))
        : 0;
      if (existe) {
        Object.assign(existe, {
          submissaoId: e.id,
          titulo: e.desafio || desafio?.titulo || existe.titulo,
          trilhaId: desafio?.trilhaId ?? existe.trilhaId,
          status: rotuloStatus,
          xp,
          url: e.url || existe.url || "",
          resumo: e.resumo || existe.resumo || ""
        });
      } else {
        submissoesHistorico.push({
          submissaoId: e.id, desafioId: id,
          titulo: e.desafio || desafio?.titulo || "",
          trilhaId: desafio?.trilhaId ?? null,
          status: rotuloStatus, xp, url: e.url || "", resumo: e.resumo || "",
          codigo: sessaoAtual.codigo || ""
        });
      }
    });
    await carregarPerfilDoTalentoLogado();
    renderTudo();
  } catch (_) {}
}

function mesclarPorId(base, recebidos) {
  if (!Array.isArray(recebidos) || !recebidos.length) return base;
  const mapa = new Map((base || []).map((item) => [item.id ?? item.codigo, item]));
  recebidos.forEach((item) => {
    const chave = item.id ?? item.codigo;
    mapa.set(chave, { ...(mapa.get(chave) || {}), ...item });
  });
  return [...mapa.values()];
}

async function inicializar() {
  try {
    const health = await fetch(API + "/actuator/health");
    if (health.ok) {
      apiOnline = true;
      try {
        const statsResponse = await fetch(API + "/api/estatisticas");
        if (statsResponse.ok) {
          const stats = await statsResponse.json();
          modoDemonstracao = stats.demonstracao === true;
        }
      } catch (_) {}
    }
  } catch (_) {
    apiOnline = false;
  }

  document.querySelectorAll(".saas-demo-only").forEach((element) => {
    element.classList.toggle("hidden", apiOnline && !modoDemonstracao);
  });

  if (!modoDemonstracao) {
    DATA.talentos = [];
    DATA.vagas = [];
    DATA.trilhas = [];
    DATA.desafios = [];
    entrevistas = [];
    submissoesHistorico = [];
    MINHAS_CANDIDATURAS = [];
    try {
      localStorage.removeItem("vhs-entrevistas");
      localStorage.removeItem("vhs-submissoes");
    } catch (_) {}
  }

  if (modoDemonstracao) {
    try {
      const s = await fetch("/data/seed.json").then((r) => r.json());
      DATA.talentos = mesclarPorId(DATA.talentos, s && s.talentos);
      DATA.vagas = mesclarPorId(DATA.vagas, s && s.vagas);
      DATA.trilhas = mesclarPorId(DATA.trilhas, s && s.trilhas);
      if (s && Array.isArray(s.desafios)) {
        DATA.desafios = mesclarPorId(DATA.desafios, s.desafios);
      }
    } catch (_) {
      try {
        const s2 = await fetch("../data/seed.json").then((r) => r.json());
        DATA.talentos = mesclarPorId(DATA.talentos, s2 && s2.talentos);
        DATA.vagas = mesclarPorId(DATA.vagas, s2 && s2.vagas);
        DATA.trilhas = mesclarPorId(DATA.trilhas, s2 && s2.trilhas);
        if (s2 && Array.isArray(s2.desafios)) {
          DATA.desafios = mesclarPorId(DATA.desafios, s2.desafios);
        }
      } catch (_) {}
    }
  }

  atualizarFiltroTrilhas();
  const fonteEl = document.getElementById("fonte");
  if (fonteEl) {
    fonteEl.textContent = apiOnline
      ? (modoDemonstracao ? "● API demo · dados fictícios" : "● API produção · dados reais")
      : "● API indisponível · nenhum dado carregado";
  }

  if (apiOnline) {
    await carregarCatalogoApi();
  } else {
    renderTudo();
  }
  carregarSessaoSalva();
  carregarEstatisticas();
  carregarMinhasCandidaturas();
  carregarCandidaturasRecebidas();
}

async function carregarCatalogoApi() {
  if (!apiOnline || (sessaoAtual && sessaoAtual.trocarSenha)) return;
  const recursos = [
    ["trilhas", "/api/trilhas"],
    ["desafios", "/api/desafios"],
    ["vagas", "/api/vagas"]
  ];
  const resultados = await Promise.allSettled(recursos.map(async ([chave, caminho]) => {
    const resposta = await apiFetch(caminho);
    if (!resposta.ok) throw new Error(`${caminho}: HTTP ${resposta.status}`);
    const dados = await resposta.json();
    if (!Array.isArray(dados)) throw new Error(`${caminho}: resposta não é uma lista`);
    return { chave, dados };
  }));
  const falhas = [];
  resultados.forEach((resultado) => {
    if (resultado.status === "rejected") {
      falhas.push(resultado.reason);
      return;
    }
    const { chave, dados } = resultado.value;
    DATA[chave] = modoDemonstracao ? mesclarPorId(DATA[chave], dados) : dados;
  });
  atualizarFiltroTrilhas();
  atualizarSeletorVagasRanking();
  renderTudo();
  if (sessaoAtual && (sessaoAtual.role === "recrutador" || sessaoAtual.role === "admin")) {
    carregarRankingDaApi();
  }
  if (falhas.length) {
    console.error("Falha ao carregar recursos da API:", falhas);
    mostrarToast("Parte do catálogo não carregou. Tente atualizar a página.");
  }
}

function atualizarFiltroTrilhas() {
  const filtro = document.getElementById("filtro-trilha");
  if (!filtro) return;
  const trilhas = Array.isArray(DATA.trilhas) ? DATA.trilhas : [];
  const selecionada = filtro.value;
  filtro.innerHTML = `<option value="">Todas as trilhas (${trilhas.length})</option>`
    + trilhas.map((trilha) =>
      `<option value="${Number(trilha.id)}">${escaparHtml(trilha.titulo)}</option>`
    ).join("");
  if (trilhas.some((trilha) => String(trilha.id) === selecionada)) {
    filtro.value = selecionada;
  }
}

async function carregarEstatisticas() {
  if (!apiOnline) return;
  try {
    const resp = await fetch(API + "/api/estatisticas");
    if (!resp.ok) return;
    const d = await resp.json();
    ESTATISTICAS = d;
    const set = (id, valor) => { const el = document.getElementById(id); if (el && valor != null) el.textContent = String(valor); };
    set("rec-total-talentos", d.talentos);
    atualizarKpisPlataforma();
    const auditoria = document.getElementById("auditoria-vies");
    if (auditoria && d.talentos) {
      auditoria.textContent = `${d.talentos} talentos avaliados sem nome, foto, gênero e CEP. `
        + "Nome desbloqueado apenas após solicitação de entrevista. Ranking ordenado por Skill Match "
        + "e trilhas concluídas, sem alteração após desbloqueio.";
    }
  } catch (_) {}
}

function atualizarKpisPlataforma() {
  const talentosDemo = DATA.talentos.filter((t) => t.ficticio !== false && !t.anonimizado).length;
  const kpiTalentos = document.getElementById("kpi-talentos");
  if (kpiTalentos) {
    kpiTalentos.textContent = modoDemonstracao
      ? `${talentosDemo}+`
      : String(ESTATISTICAS.talentos || 0);
  }
  const kpiVagas = document.getElementById("kpi-vagas");
  if (kpiVagas) kpiVagas.textContent = String(DATA.vagas.length);
}

function vagasPermitidasParaSessao(vagas = DATA.vagas) {
  if (!Array.isArray(vagas)) return [];
  if (!sessaoAtual || sessaoAtual.role !== "recrutador") return vagas;
  const recrutadorId = Number(sessaoAtual.recrutadorId);
  if (!Number.isInteger(recrutadorId)) return [];
  return vagas.filter((vaga) => Number(vaga.recrutadorId) === recrutadorId);
}

function atualizarSeletorVagasRanking() {
  const select = document.getElementById("select-vaga-ranking");
  if (!select) return;
  const vagas = vagasPermitidasParaSessao();
  if (!vagas.some((vaga) => Number(vaga.id) === Number(vagaRankingId))) {
    vagaRankingId = vagas.length ? Number(vagas[0].id) : 0;
  }
  select.innerHTML = vagas.length
    ? vagas.map((vaga) => `<option value="${Number(vaga.id)}">Vaga ${Number(vaga.id)} · ${escaparHtml(vaga.titulo)}${vaga.empresa ? ` (${escaparHtml(vaga.empresa)})` : ""}</option>`).join("")
    : '<option value="">Nenhuma vaga disponível</option>';
  select.disabled = !vagas.length;
  if (vagas.length) select.value = String(vagaRankingId);
}

async function carregarRankingDaApi() {
  if (!sessaoAtual || !apiOnline) return;
  if (sessaoAtual.role !== "recrutador" && sessaoAtual.role !== "admin") return;
  if (sessaoAtual.role === "recrutador"
      && !vagasPermitidasParaSessao().some((vaga) => Number(vaga.id) === Number(vagaRankingId))) return;
  try {
    const resp = await apiFetch("/api/ranking?vaga=" + vagaRankingId);
    if (!resp.ok) return;
    const lista = await resp.json();
    if (!Array.isArray(lista)) return;
    lista.forEach((r) => {
      const existente = DATA.talentos.find((t) => Number(t.id) === Number(r.talentoId))
        || DATA.talentos.find((t) => t.codigo === r.codigo);
      const item = {
        id: Number(r.talentoId) || (existente ? existente.id : 0),
        codigo: r.codigo, municipio: r.municipio, xp: r.xp,
        estado: existente?.estado || "RS",
        competencias: existente?.competencias || [],
        trilhasIds: existente?.trilhasIds || [],
        ficticio: existente ? existente.ficticio !== false : false,
        match: r.match,
        aderenciaServidor: typeof r.aderencia === "number" ? r.aderencia : undefined,
        vagaAderencia: Number(vagaRankingId),
        trilhasConcluidas: typeof r.trilhasConcluidas === "number" ? r.trilhasConcluidas : existente?.trilhasConcluidas,
        candidatou: !!r.candidatou
      };
      if (existente) Object.assign(existente, item);
      else DATA.talentos.push(item);
    });
    renderTudo();
    renderRanking();
    renderEntregasRecrutador();
  } catch (_) {}
}

function fmtPct(val) {
  return String(val).replace(".", ",");
}

function calcularMatch(talento) {
  if (typeof talento.match === "number") return talento.match;
  const comps = (talento.competencias || []).filter((c) => c.validada !== false);
  if (!comps.length) return 0;
  const soma = comps.reduce((acc, c) => acc + Number(c.proficiencia || 0), 0);
  return Math.round((soma / comps.length) * 10) / 10;
}

function avaliacaoIAParaVaga(talento, vaga) {
  const comps = {};
  (talento.competencias || []).forEach((c) => { if (c.validada !== false) comps[c.nome] = c.proficiencia || 0; });
  const requisitos = ((vaga && vaga.requisitos) || (VAGA_DETALHE[vaga && vaga.id] || {}).requisitos || []).map((r) => r[0]);
  if (!Object.keys(comps).length) {
    return { recomendacao: "Sem evidência para avaliar", resumo: "Nenhuma competência validada ainda: entregue um desafio para a pré-validação registrar sua prática.", fortes: [], fracos: requisitos.slice(0, 3) };
  }
  const fortes = [], fracos = [];
  requisitos.forEach((nome) => {
    const nota = comps[nome] || 0;
    if (nota >= 70) fortes.push(`${nome} (${nota}/100)`);
    else if (!nota) fracos.push(`${nome}: sem evidência`);
    else fracos.push(`${nome} (${nota}/100)`);
  });
  const ader = aderenciaVaga(talento, vaga);
  const recomendacao = ader >= 60 && fortes.length >= 2 ? "Recomendado para entrevista"
    : ader >= 35 || fortes.length ? "Entrevista possível: validar pontos com perguntas técnicas"
    : "Ainda não recomendado para entrevista";
  return { recomendacao, resumo: `Aderência ${fmtPct(ader)}% · ${fortes.length} ponto(s) forte(s)`, fortes: fortes.slice(0, 4), fracos: fracos.slice(0, 4) };
}

function trilhasRelacionadasConcluidas(talento, vaga) {
  const relacionadas = (vaga && vaga.trilhasRelacionadas) || [];
  const feitas = (talento && talento.trilhasIds) || [];
  return relacionadas.filter((id) => feitas.includes(id)).length;
}

function aderenciaVaga(talento, vaga) {
  if (talento && typeof talento.aderenciaServidor === "number" && Number(talento.vagaAderencia) === Number(vaga && vaga.id)) {
    return talento.aderenciaServidor;
  }
  const requisitos = (vaga && vaga.requisitos) || (VAGA_DETALHE[vaga && vaga.id] || {}).requisitos || [];
  const comps = {};
  (talento.competencias || []).forEach((c) => { comps[c.nome] = c.proficiencia; });
  let soma = 0, pesos = 0;
  requisitos.forEach(([nome, peso]) => { soma += (comps[nome] || 0) * peso; pesos += peso; });
  const cobertura = pesos ? soma / pesos : 0;
  const trilhasFeitas = trilhasRelacionadasConcluidas(talento, vaga);
  const totalTrilhas = ((vaga && vaga.trilhasRelacionadas) || []).length || 1;
  const bonusTrilhas = (trilhasFeitas / totalTrilhas) * 15;
  const bonusLocal = vaga && talento.municipio === vaga.municipio ? 3 : vaga && talento.estado === vaga.estado ? 2 : vaga && vaga.modalidade === "remoto" ? 1 : 0;
  const score = Math.round((calcularMatch(talento) * 0.55 + cobertura * 0.30 + bonusTrilhas + bonusLocal) * 10) / 10;
  return Math.min(99, score);
}

function talentosDemonstracao() {
  const ficticios = DATA.talentos.filter((t) => t.ficticio === true || t.ficticio === undefined);
  if (sessaoAtual && sessaoAtual.role === "talento") return [];
  return ficticios;
}

function talentosReais() {
  return DATA.talentos.filter((t) => t.ficticio === false && !t.anonimizado);
}

function obterRankingOrdenado() {
  return talentosDemonstracao().concat(talentosReais())
    .map((t) => ({ ...t, match: calcularMatch(t) }))
    .sort((a, b) => b.match - a.match
      || (b.trilhasConcluidas || 0) - (a.trilhasConcluidas || 0));
}

function obterTalentoAtivo() {
  if (sessaoAtual && sessaoAtual.role === "talento") {
    if (!PERFIL_PROPRIO.codigo && sessaoAtual.codigo) {
      PERFIL_PROPRIO.codigo = sessaoAtual.codigo;
      PERFIL_PROPRIO.nome = sessaoAtual.nome || "";
      PERFIL_PROPRIO.municipio = sessaoAtual.municipio || "";
      PERFIL_PROPRIO.competencias = PERFIL_PROPRIO.competencias || [];
      PERFIL_PROPRIO.xp = PERFIL_PROPRIO.xp || 0;
    }
    return PERFIL_PROPRIO;
  }
  return talentosDemonstracao().find((t) => t.codigo === talentoAtivoCodigo) || obterRankingOrdenado()[0];
}

function atualizarFunilRecrutador(ranqueados = obterRankingOrdenado().length) {
  const candidaturas = (CANDIDATURAS_RECEBIDAS || []).flatMap((bloco) => bloco.lista || []);
  const emTriagem = candidaturas.filter((c) => String(c.status || "").toUpperCase() === "EM_ANALISE").length;
  const entrevistasSolicitadas = entrevistas.length;
  const base = Math.max(ranqueados, emTriagem, entrevistasSolicitadas, 1);
  const valores = [
    ["funil-ranq", "funil-ranq-bar", ranqueados],
    ["funil-triagem", "funil-triagem-bar", emTriagem],
    ["funil-ent", "funil-ent-bar", entrevistasSolicitadas]
  ];
  valores.forEach(([id, barraId, valor]) => {
    const texto = document.getElementById(id);
    const barra = document.getElementById(barraId);
    if (texto) texto.textContent = String(valor);
    if (barra) barra.style.width = `${Math.round((valor / base) * 100)}%`;
  });
  const total = document.getElementById("stat-entrevistas");
  if (total) total.textContent = String(entrevistasSolicitadas);
}

const EIXOS_COMPETENCIA = [
  { label: "Análise de Dados / Automação", competencias: ["Análise de Dados", "Automação"] },
  { label: "Eficiência Energética / Solar", competencias: ["Eficiência Energética", "Energia Solar"] },
  { label: "Organização", competencias: ["Organização"] },
  { label: "Resolução de Problemas", competencias: ["Resolução de Problemas"] },
  { label: "Comunicação", competencias: ["Comunicação"] }
];

const COMPETENCIA_POR_TRILHA = {
  1: "Análise de Dados",
  2: "Eficiência Energética",
  3: "Comunicação",
  4: "Energia Solar",
  5: "Automação",
  6: "Análise de Dados",
  7: "Automação",
  8: "Organização",
  9: "Organização",
  10: "Comunicação",
  11: "Energia Solar",
  12: "Resolução de Problemas",
  13: "Organização",
  14: "Comunicação"
};

function normalizarCompetencia(valor) {
  return String(valor || "").toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "").trim();
}

function dadosMapaCompetencias(talento) {
  const pontuacoes = EIXOS_COMPETENCIA.map(() => []);
  const competencias = (talento.competencias || []).filter((c) => c.validada !== false);
  const competenciasDiretas = new Set();
  const adicionar = (nome, valor) => {
    const nomeNormalizado = normalizarCompetencia(nome);
    const eixo = EIXOS_COMPETENCIA.findIndex((item) =>
      item.competencias.some((competencia) => normalizarCompetencia(competencia) === nomeNormalizado));
    if (valor === null || valor === undefined || valor === "") return;
    const proficiencia = Number(valor);
    if (eixo >= 0 && Number.isFinite(proficiencia)) {
      pontuacoes[eixo].push(Math.min(100, Math.max(0, proficiencia)));
      competenciasDiretas.add(nomeNormalizado);
    }
  };

  competencias.forEach((c) => adicionar(c.nome || c.nomeCompetencia, c.proficiencia));

  if (sessaoAtual && sessaoAtual.role === "talento" && talento.codigo === sessaoAtual.codigo) {
    submissoesHistorico
      .filter((submissao) => submissao.codigo === talento.codigo
        && normalizarCompetencia(submissao.status) === "aprovado")
      .forEach((submissao) => {
        const desafioId = Number(submissao.desafioId);
        const desafio = DATA.desafios.find((item) => Number(item.id) === desafioId);
        const trilhaId = Number(submissao.trilhaId || desafio?.trilhaId);
        const trilha = DATA.trilhas.find((item) => Number(item.id) === trilhaId);
        const competencia = trilha?.competencia || COMPETENCIA_POR_TRILHA[trilhaId];
        const area = normalizarCompetencia(trilha?.area);
        const competenciaDaArea = competencias.find((item) =>
          [item.categoria, item.nome].some((nome) => normalizarCompetencia(nome) === area));
        if (competencia && competenciaDaArea
          && !competenciasDiretas.has(normalizarCompetencia(competencia))) {
          adicionar(competencia, competenciaDaArea.proficiencia);
        }
      });
  }

  return EIXOS_COMPETENCIA.map((eixo, indice) => ({
    label: eixo.label,
    valor: pontuacoes[indice].length
      ? pontuacoes[indice].reduce((soma, valor) => soma + valor, 0) / pontuacoes[indice].length
      : null
  }));
}

function radarSVG(talento, holo = false) {
  const dados = dadosMapaCompetencias(talento);
  const labels = dados.map((item) => item.label);
  const valores = dados.map((item) => item.valor || 0);

  const cx = 150;
  const cy = 122;
  const R = 82;
  const uid = holo ? "holo" : "std";

  const ponto = (idx, raioPct) => {
    const ang = -Math.PI / 2 + (idx * 2 * Math.PI) / 5;
    return [
      (cx + Math.cos(ang) * R * (raioPct / 100)).toFixed(1),
      (cy + Math.sin(ang) * R * (raioPct / 100)).toFixed(1)
    ];
  };

  const grades = [25, 50, 75, 100]
    .map((nivel) => {
      const pts = labels.map((_, i) => ponto(i, nivel).join(",")).join(" ");
      return `<polygon points="${pts}" fill="none" stroke="rgba(52,211,153,0.22)" stroke-width="1" />`;
    })
    .join("");

  const eixos = labels
    .map((_, i) => {
      const [x, y] = ponto(i, 100);
      return `<line x1="${cx}" y1="${cy}" x2="${x}" y2="${y}" stroke="rgba(34,211,238,0.22)" stroke-width="1" />`;
    })
    .join("");

  const poligono = valores.map((v, i) => ponto(i, v).join(",")).join(" ");

  const pontosLuminosos = valores
    .map((v, i) => {
      const [x, y] = ponto(i, v);
      return `
        <circle cx="${x}" cy="${y}" r="6" fill="rgba(52,211,153,0.28)" />
        <circle cx="${x}" cy="${y}" r="3.4" fill="#34d399" stroke="#ffffff" stroke-width="1" />
      `;
    })
    .join("");

  const textos = labels
    .map((lbl, i) => {
      const [x, y] = ponto(i, 123);
      return `<text x="${x}" y="${y}" fill="currentColor" opacity="0.78" font-size="11" font-weight="700" text-anchor="middle">${escaparHtml(lbl)}</text>`;
    })
    .join("");

  return `
    <svg viewBox="0 0 300 248" width="100%" style="max-width:330px;overflow:visible">
      <defs>
        <linearGradient id="radarGrad-${uid}" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stop-color="#34d399" stop-opacity="0.38" />
          <stop offset="100%" stop-color="#06b6d4" stop-opacity="0.24" />
        </linearGradient>
      </defs>
      ${grades}
      ${eixos}
      <polygon points="${poligono}" fill="url(#radarGrad-${uid})" stroke="#34d399" stroke-width="2.2" />
      ${pontosLuminosos}
      ${textos}
    </svg>
  `;
}

function renderTudo() {
  const rank = obterRankingOrdenado();
  const ativo = obterTalentoAtivo() || { codigo: "Visitante", municipio: "", estado: "", xp: 0, competencias: [], trilhasIds: [] };

  const baseVisivel = talentosDemonstracao();
  atualizarKpisPlataforma();

  const recTotal = document.getElementById("rec-total-talentos");
  if (recTotal) recTotal.textContent = String(baseVisivel.length + talentosReais().length);

  const funilRanq = document.getElementById("funil-ranq");
  if (funilRanq) funilRanq.textContent = String(baseVisivel.length);
  atualizarFunilRecrutador(rank.length);


  const rl = document.getElementById("radar-landing");
  if (rl) rl.innerHTML = rank[0] ? radarSVG(rank[0]) : "";

  const rt = document.getElementById("radar-talento");
  if (rt) {
    const html = radarSVG(ativo);
    if (rt.innerHTML !== html) rt.innerHTML = html;   // perfil mudou (XP/competência) -> mapa muda
  }

  const saud = document.getElementById("talento-saudacao");
  if (saud) {
    if (sessaoAtual && sessaoAtual.role === "talento") {
      const nome = sessaoAtual.nome || ativo.nome || "Talento";
      saud.textContent = `Olá, ${nome} (${ativo.codigo}). Seu painel mostra apenas o seu perfil: complete o currículo, faça as trilhas e os desafios para ganhar XP.`;
    } else {
      saud.textContent = `Olá, ${ativo.codigo} (${ativo.municipio}, ${ativo.estado}). Seu potencial conecta você a oportunidades reais.`;
    }
  }

  const xpTxt = document.getElementById("xptext");
  if (xpTxt) xpTxt.textContent = `${ativo.xp} / 500 XP`;

  const xpBar = document.getElementById("xpbar");
  if (xpBar) xpBar.style.width = `${Math.min(100, Math.round((ativo.xp / 500) * 100))}%`;

  const xpFaltam = document.getElementById("xp-faltam");
  if (xpFaltam) xpFaltam.textContent = `Faltam ${Math.max(0, 500 - ativo.xp)} XP para o próximo nível.`;

  const scoresEl = document.getElementById("scores-categorias");
  if (scoresEl) {
    scoresEl.innerHTML = dadosMapaCompetencias(ativo)
      .map(({ label, valor }) => `<div class="mini-score-card"><small>${escaparHtml(label)}</small><strong>${valor === null ? "—" : Number(valor.toFixed(1))} <small>/100</small></strong></div>`)
      .join("");
  }

  const compBars = document.getElementById("comp-bars");
  if (compBars) {
    compBars.innerHTML = dadosMapaCompetencias(ativo)
      .map(({ label, valor }) => {
        const largura = valor === null ? 0 : Math.min(100, Math.max(0, valor));
        const nota = valor === null ? "Sem evidência" : `${Number(valor.toFixed(1))}%`;
        return `<div class="bar-row"><span>${escaparHtml(label)}</span><div class="progress-track"><div class="progress-fill" style="width:${largura}%"></div></div><strong>${nota}</strong></div>`;
      })
      .join("");
  }

  popularSeletorTalentosPorEstado(estadoSelecionadoTalento);
  renderVagasTalento();
  renderTrilhas();
  renderDesafios();
  selecionarDesafio(desafioSelecionadoId, false);
  renderVagas();
  renderCandidaturas();
  renderRanking();
  renderKanban();
  atualizarPainelNovoTalento();
}

function renderVagasTalento() {
  const el = document.getElementById("vagas-talento");
  if (!el) return;
  const ativo = obterTalentoAtivo();
  if (!ativo) {
    el.innerHTML = '<p class="muted-sm">Entre como talento para ver recomendações personalizadas.</p>';
    return;
  }
  const temDados = (ativo && (ativo.competencias || []).length > 0) || (ativo && (ativo.trilhasIds || []).length > 0);

  const listaVagasPainel = (estadoSelecionadoTalento !== "TODOS"
    ? DATA.vagas.filter((v) => !v.estado || v.estado === estadoSelecionadoTalento)
    : DATA.vagas.slice()
  )
    .sort((a, b) => trilhasRelacionadasConcluidas(ativo, b) - trilhasRelacionadasConcluidas(ativo, a))
    .slice(0, 6);

  const nv = document.getElementById("nvagas");
  if (nv) nv.textContent = String(listaVagasPainel.length).padStart(2, "0");

  el.innerHTML = listaVagasPainel
    .map((v, idx) => {
      const det = VAGA_DETALHE[v.id] || { tags: ["Competência Validada", "ESG"] };
      const pct = aderenciaVaga(ativo, v);
      return `
        <div class="job-match-card ${idx === 0 ? "featured" : ""}">
          <div>
            <h3 style="margin:0 0 4px">${v.titulo}</h3>
            <p class="muted-sm" style="margin:0">${v.empresa} · ${v.municipio}, ${v.estado || "RS"} · ${v.modalidade}</p>
            <div class="chip-row">
              ${det.tags.map((t, i) => `<span class="${i === 1 ? "chip-green" : "chip-blue"}">${t}</span>`).join("")}
            </div>
            <p class="muted-sm" style="margin:12px 0 0">${trilhasRelacionadasConcluidas(ativo, v)}/${(v.trilhasRelacionadas || []).length} trilhas relacionadas concluídas · quem fez mais trilhas relacionadas tem maior destaque no match.</p>
            ${(() => {
              const ia = avaliacaoIAParaVaga(ativo, v);
              return `<div class="cand-ia"><strong>🤖 ${escaparHtml(ia.recomendacao)}</strong>
                <span class="muted-sm">${escaparHtml(ia.resumo)}</span>
                ${ia.fortes.length ? `<span class="cand-forte">+ ${ia.fortes.map(escaparHtml).join(" · ")}</span>` : ""}
                ${ia.fracos.length ? `<span class="cand-fraco">− ${ia.fracos.map(escaparHtml).join(" · ")}</span>` : ""}</div>`;
            })()}
          </div>
          <div class="job-match-right">
            <div class="match-pill-box">
              <strong>${temDados ? fmtPct(pct) + "%" : "—"}</strong>
              <span>${temDados ? "ADERÊNCIA À VAGA" : "SEM COMPETÊNCIA VALIDADA"}</span>
            </div>
            <button class="btn-primary-sm" onclick="verVagaModal(${v.id})">Ver Detalhes</button>
            ${(MINHAS_CANDIDATURAS || []).some((c) => c.vagaId === v.id)
              ? '<span class="pill-green-soft" style="margin-top:6px;display:inline-block">✓ candidatura enviada</span>'
              : `<button class="btn-outline-sm" style="margin-top:6px" onclick="enviarCandidatura(${v.id})">Candidatar-se</button>`}
          </div>
        </div>
      `;
    })
    .join("");
}

function trilhaCardHTML(tr, estado, ativo) {
  const desafio = (DATA.desafios || []).find((d) => Number(d.trilhaId) === Number(tr.id));
  const compsAtivo = (ativo.competencias || []).map((c) => c.nome);
  const combina = tr.competencia && compsAtivo.includes(tr.competencia);
  const selo = estado === "finalizada" ? '<span class="pill-green-soft">✓ Finalizada</span>'
    : estado === "andamento" ? '<span class="pill-blue-soft">Em andamento</span>'
    : combina ? '<span class="pill-green-soft">★ Combina com seu perfil</span>' : `<span class="scale-pill">${escaparHtml(tr.area)}</span>`;
  const detalhes = [tr.area, tr.duracaoHoras ? `${tr.duracaoHoras}h` : "",
    tr.xp ? `+${tr.xp} XP` : "", tr.competencia ? `valida ${tr.competencia}` : ""].filter(Boolean).join(" · ");
  return `<div class="desafio-card">
    <div class="card-top-row"><strong>${escaparHtml(tr.titulo)}</strong>${selo}</div>
    ${detalhes ? `<p class="muted-sm">${escaparHtml(detalhes)}</p>` : ""}
    ${tr.youtube ? `<p class="muted-sm"><a href="${escaparHtml(tr.youtube)}" target="_blank" rel="noopener">▶ Assistir no YouTube sobre o tema</a></p>` : ""}
    ${desafio ? `<p class="muted-sm"><strong>Desafio da trilha:</strong> ${escaparHtml(desafio.titulo)} (+${desafio.xpRecompensa} XP) · <a href="#" onclick="selecionarDesafio(${desafio.id}); return false;">Abrir desafio ↓</a></p>` : ""}
  </div>`;
}

function renderTrilhas() {
  const ativo = sessaoAtual && sessaoAtual.role === "talento"
    ? obterTalentoAtivo()
    : { competencias: [], trilhasIds: [] };
  const compsAtivo = (ativo.competencias || []).map((c) => c.nome);
  const feitas = new Set((ativo.trilhasIds || ativo.trilhasConcluidas || []).map(Number));
  const entreguesPorTrilha = {};
  const codigo = ativo.codigo || sessaoAtual?.codigo;
  const historico = sessaoAtual && sessaoAtual.role === "talento"
    ? submissoesHistorico.filter((x) => x.codigo === codigo)
    : [];
  historico.forEach((x) => {
    const t = DATA.trilhas.find((tr) => tr.id === x.trilhaId);
    if (!t) return;
    (entreguesPorTrilha[t.id] = entreguesPorTrilha[t.id] || []).push(x);
  });

  const andamento = [], finalizadas = [], disponiveis = [];
  (DATA.trilhas || []).forEach((tr) => {
    const entregas = entreguesPorTrilha[tr.id] || [];
    if (feitas.has(Number(tr.id))) finalizadas.push(tr);
    else if (entregas.length) andamento.push(tr);
    else disponiveis.push(tr);
  });
  disponiveis.sort((a, b) => Number(compsAtivo.includes(b.competencia)) - Number(compsAtivo.includes(a.competencia)));

  const pintar = (id, lista, estado, vazio) => {
    const el = document.getElementById(id);
    if (!el) return;
    el.innerHTML = lista.length
      ? lista.map((tr) => trilhaCardHTML(tr, estado, ativo)).join("")
      : `<p class="muted-sm">${vazio}</p>`;
  };
  pintar("trilhas-andamento", andamento, "andamento", "Nenhuma trilha em andamento. Comece por uma das disponíveis.");
  pintar("trilhas-finalizadas", finalizadas, "finalizada", "Nenhuma trilha finalizada ainda: entregue um desafio e aguarde a validação.");
  pintar("trilhas-lista", disponiveis, "disponivel", "Você já está em todas as trilhas disponíveis.");

  const set = (id, n) => { const el = document.getElementById(id); if (el) el.textContent = String(n); };
  set("trilhas-andamento-count", andamento.length);
  set("trilhas-finalizadas-count", finalizadas.length);
  set("trilhas-disponiveis-count", disponiveis.length);
  renderDesafios();
}

function atualizarProgressoArena() {
  const card = document.getElementById("arena-progresso-card");
  if (!card) return;
  const talentoLogado = sessaoAtual && sessaoAtual.role === "talento";
  card.classList.toggle("hidden", !talentoLogado);
  if (!talentoLogado) return;

  const desafioSelecionado = DATA.desafios.find((d) => Number(d.id) === Number(desafioSelecionadoId));
  const filtro = document.getElementById("filtro-trilha")?.value || "";
  const trilhaId = Number(filtro || desafioSelecionado?.trilhaId || 0);
  const trilha = DATA.trilhas.find((t) => Number(t.id) === trilhaId);
  const desafiosDaTrilha = DATA.desafios.filter((d) => Number(d.trilhaId) === trilhaId);
  const codigo = PERFIL_PROPRIO.codigo || sessaoAtual.codigo;
  const aprovadas = submissoesHistorico.filter((s) => {
    const desafio = DATA.desafios.find((d) => Number(d.id) === Number(s.desafioId));
    const idTrilha = Number(s.trilhaId ?? desafio?.trilhaId);
    return s.codigo === codigo && idTrilha === trilhaId
      && String(s.status || "").toUpperCase() === "APROVADO";
  });
  const desafiosAprovados = new Set(aprovadas.map((s) => Number(s.desafioId))).size;
  const xp = aprovadas.reduce((total, s) => {
    const desafio = DATA.desafios.find((d) => Number(d.id) === Number(s.desafioId));
    return total + Number(s.xpGanho ?? s.xp ?? desafio?.xpRecompensa ?? 0);
  }, 0);
  const percentual = desafiosDaTrilha.length
    ? Math.min(100, Math.round((desafiosAprovados / desafiosDaTrilha.length) * 100))
    : 0;

  const titulo = document.getElementById("arena-trilha-titulo");
  const badge = document.getElementById("arena-xp-badge");
  const texto = document.getElementById("arena-progresso-txt");
  const barra = document.getElementById("arena-progresso-bar");
  const pct = document.getElementById("arena-progresso-pct");
  if (titulo) titulo.textContent = trilha?.titulo || "Trilha selecionada";
  if (badge) badge.textContent = `${xp} XP conquistados`;
  if (texto) texto.textContent = `${desafiosAprovados} de ${desafiosDaTrilha.length} desafios aprovados nesta trilha`;
  if (barra) barra.style.width = `${percentual}%`;
  if (pct) pct.textContent = `${percentual}%`;
}

function statusDesafio(d) {
  const minhas = sessaoAtual && sessaoAtual.role === "talento"
    ? submissoesHistorico.filter((x) => x.codigo === (PERFIL_PROPRIO.codigo || sessaoAtual.codigo)
      && Number(x.desafioId) === Number(d.id))
    : [];
  if (minhas.some((x) => (x.status || "").toUpperCase().includes("APROVADO"))) return "finalizado";
  if (minhas.length) return "analise";
  return "disponivel";
}

function atualizarAcessoDesafios() {
  const podeEnviar = !!sessaoAtual && sessaoAtual.role === "talento";
  const formulario = document.getElementById("challenge-submit-form");
  const aviso = document.getElementById("challenge-submit-auth");
  if (formulario) formulario.classList.toggle("hidden", !podeEnviar);
  if (aviso) aviso.classList.toggle("hidden", podeEnviar);
}

function renderDesafios() {
  atualizarAcessoDesafios();
  const ft = document.getElementById("filtro-trilha")?.value || "";
  const fs = document.getElementById("filtro-status")?.value || "";

  const grupos = { disponivel: [], analise: [], finalizado: [] };
  DATA.desafios.forEach((d) => {
    if (ft && String(d.trilhaId) !== ft) return;
    grupos[statusDesafio(d)].push(d);
  });

  const cardHTML = (d) => {
    const det = DESAFIO_DETALHE[d.id] || {
      categoria: "Verde / ESG", nivel: "Nível 2",
      objetivo: "Execute o micro-desafio prático e envie o link da entrega."
    };
    const st = statusDesafio(d);
    const sel = d.id === desafioSelecionadoId ? "selected" : "";
    const rotulo = st === "finalizado" ? "Aprovado" : st === "analise" ? "Em análise" : "Disponível";
    return `
      <div class="desafio-card ${sel}" onclick="selecionarDesafio(${d.id})">
        <div class="card-top-row">
          <span class="muted-caps">DESAFIO ${d.id}</span>
          <span class="scale-pill">${det.nivel}</span>
        </div>
        <h3 style="margin:10px 0 6px">${escaparHtml(d.titulo)}</h3>
        <p class="muted-sm" style="margin:0 0 12px">${escaparHtml(det.objetivo)}</p>
        <div class="card-top-row">
          <span class="pill-green-soft">${escaparHtml(det.categoria)}</span>
          <strong class="xp-green-text">+${d.xpRecompensa} XP</strong>
        </div>
        <div class="card-bottom-line">
          <span class="status-badge ${st === "finalizado" ? "ok" : "warn"}">${rotulo}</span>
          <span class="link-green">${st === "disponivel" ? "Abrir entrega →" : "Ver entrega →"}</span>
        </div>
      </div>`;
  };

  const pintar = (id, lista, vazio) => {
    const el = document.getElementById(id);
    if (!el) return;
    el.innerHTML = lista.length ? lista.map(cardHTML).join("") : `<p class="muted-sm">${vazio}</p>`;
  };
  const visivel = (st) => !fs || (fs === "Aprovado" && st === "finalizado") || (fs === "Pendente" && st === "analise");
  const g = (st) => (visivel(st) ? grupos[st] : []);

  pintar("desafios-disponiveis", g("disponivel"), "Nenhum desafio disponível com este filtro.");
  pintar("desafios-analise", g("analise"), "Nenhuma entrega em análise.");
  pintar("desafios-finalizados", g("finalizado"), "Nenhum desafio finalizado ainda.");

  const set = (id, n) => { const el = document.getElementById(id); if (el) el.textContent = String(n); };
  set("arena-count-disponiveis", g("disponivel").length);
  set("arena-count-analise", g("analise").length);
  set("arena-count-finalizados", g("finalizado").length);
  atualizarProgressoArena();
}

function selecionarDesafio(id, abrirModal = true) {
  desafioSelecionadoId = id;
  const d = DATA.desafios.find((x) => x.id === id) || DATA.desafios[0];
  if (!d) return;
  const det = DESAFIO_DETALHE[d.id] || {
    categoria: "Verde / ESG",
    duracao: "40 min",
    nivel: "Nível 2",
    objetivo: "Conclua o desafio prático e envie a URL pública para validação.",
    passos: ["Realize a atividade prática.", "Documente os indicadores.", "Envie o link abaixo."]
  };

  const setText = (elId, txt) => {
    const el = document.getElementById(elId);
    if (el) el.textContent = txt;
  };

  setText("drawer-kicker", `ENTREGA DO DESAFIO ${d.id}`);
  setText("drawer-xp", `+${d.xpRecompensa} XP`);
  setText("drawer-cat", det.categoria);
  setText("drawer-meta", `${det.nivel} · ${det.duracao}`);
  setText("drawer-subtitulo", d.titulo);
  setText("drawer-objetivo", det.objetivo);
  atualizarAcessoDesafios();

  const passosEl = document.getElementById("drawer-passos");
  if (passosEl) {
    passosEl.innerHTML = det.passos.map((p) => `<li>${p}</li>`).join("");
  }

  renderDesafios();
  if (abrirModal && window.matchMedia("(max-width: 900px)").matches) {
    abrirDesafioModalMobile();
  }
}

function abrirDesafioModalMobile() {
  const drawer = document.getElementById("drawer-desafio");
  const backdrop = document.getElementById("challenge-modal-backdrop");
  if (!drawer || !backdrop) return;

  drawer.classList.add("mobile-modal-open");
  drawer.setAttribute("role", "dialog");
  drawer.setAttribute("aria-modal", "true");
  backdrop.classList.remove("hidden");
  document.body.classList.add("desafio-modal-aberto");
  document.getElementById("drawer-fechar-mobile")?.focus();
}

function fecharDesafioModal() {
  const drawer = document.getElementById("drawer-desafio");
  const backdrop = document.getElementById("challenge-modal-backdrop");
  if (!drawer || !backdrop) return;

  drawer.classList.remove("mobile-modal-open");
  drawer.removeAttribute("role");
  drawer.removeAttribute("aria-modal");
  backdrop.classList.add("hidden");
  document.body.classList.remove("desafio-modal-aberto");
}

const CRITERIOS_IA = {
  101: ["consumo", "kwh", "solar", "economia", "melhoria"],
  102: ["impacto", "indicador", "ação", "prazo", "responsável"],
  103: ["indicador", "gráfico", "média", "conclusão", "painel"]
};

function analisarEntregaIA(desafio, resumo, url) {
  const texto = String(resumo || "").toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
  const criterios = CRITERIOS_IA[desafio.id] || ["indicador", "ação", "resultado", "prazo"];
  const atendidos = criterios.filter((c) => texto.includes(c.normalize("NFD").replace(/[\u0300-\u036f]/g, "")));
  const temNumero = /\d/.test(texto);
  const temLink = /^https?:\/\/.+\..+/.test(String(url || ""));
  let score = Math.round((atendidos.length / criterios.length) * 60);
  if (texto.length >= 120) score += 15;
  else if (texto.length >= 60) score += 8;
  if (temNumero) score += 15;
  if (temLink) score += 10;
  score = Math.min(100, score);
  const faltando = criterios.filter((c) => !atendidos.includes(c));
  if (faltando.length) score = Math.min(score, 74);
  if (atendidos.length * 2 < criterios.length) score = Math.min(score, 49);
  const veredito = score >= 75 ? "Recomendado para aprovação" : score >= 50 ? "Revisar antes de aprovar" : "Entrega incompleta";
  return {
    score,
    veredito,
    atendidos,
    faltando,
    temNumero,
    temLink,
    feedback: faltando.length ? `Faltou evidenciar: ${faltando.join(", ")}.` : "Todos os critérios do desafio foram evidenciados no resumo."
  };
}

async function validarComIA() {
  if (!sessaoAtual || sessaoAtual.role !== "talento") {
    abrirModalCadastro();
    return null;
  }
  const d = DATA.desafios.find((x) => x.id === desafioSelecionadoId) || DATA.desafios[0];
  const resumo = document.getElementById("drawer-texto")?.value || "";
  const url = document.getElementById("drawer-url")?.value || "";
  let analise = analisarEntregaIA(d, resumo, url);
  if (apiOnline) {
    try {
      const resp = await apiFetch("/api/validacao-ia", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ desafioId: d.id, resumo, urlEntrega: url })
      });
      if (resp.ok) analise = await resp.json();
    } catch (_) {}
  }
  exibirAnaliseIA(analise);
  return analise;
}

function exibirAnaliseIA(analise) {
  const el = document.getElementById("ia-resultado");
  if (!el || !analise) return;
  const linkInfo = analise.linkAnalise;
  const linkTxt = linkInfo ? (linkInfo.valido === false ? "inválido" : linkInfo.relevante === false ? "genérico ou sem relação com o desafio, revisar" : "válido") : (analise.temLink ? "válido" : "inválido ou ausente");
  const rotulo = analise.score >= 75 ? "Critérios atendidos" : "Estrutura detectada no texto (palavras-chave)";
  const faltando = (analise.faltando || []).map(escaparHtml);
  const faltTxt = faltando.length ? ` · Faltou evidenciar: ${faltando.join(", ")}` : "";
  el.innerHTML = `<div class="drawer-box" style="margin-bottom:12px">
    <strong>Pré-validação por IA: ${escaparHtml(analise.score)}/100 — ${escaparHtml(analise.veredito || "")}</strong>
    <p class="muted-sm" style="margin:8px 0 0">${escaparHtml(analise.feedback || "")}</p>
    <p class="muted-sm" style="margin:4px 0 0">${rotulo}: ${(analise.atendidos || []).map(escaparHtml).join(", ") || "nenhuma ainda"}${faltTxt} · Números no texto: ${analise.temNumero ? "sim" : "não"} · Link: ${linkTxt}</p>
    <p class="muted-sm" style="margin:4px 0 0">Pré-validação automática pelos critérios do desafio.</p>
  </div>`;
}

async function enviarDrawer() {
  if (!sessaoAtual || sessaoAtual.role !== "talento") {
    abrirModalCadastro();
    return;
  }
  const urlInput = document.getElementById("drawer-url");
  const textoInput = document.getElementById("drawer-texto");
  const url = (urlInput?.value || "").trim();
  const d = DATA.desafios.find((x) => x.id === desafioSelecionadoId) || DATA.desafios[0];
  if (!d) return mostrarToast("Nenhum desafio está disponível no momento.");
  if (!url) return mostrarToast("Informe o link da sua entrega antes de enviar.");

  let submissaoId = null;
  let analiseIA = null;
  if (apiOnline) {
    try {
      const resp = await apiFetch("/api/submissoes", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          talentoId: sessaoAtual && sessaoAtual.talentoId,
          desafioId: d.id,
          urlEntrega: url,
          resumo: textoInput?.value || ""
        })
      });
      const resposta = await resp.json().catch(() => ({}));
      if (!resp.ok) throw new Error(resposta.erro || resposta.message || "Não foi possível registrar a entrega.");
      submissaoId = resposta.submissaoId;
      analiseIA = resposta.analiseIA || null;
    } catch (error) {
      mostrarToast(error.message || "Não foi possível conectar à API para registrar a entrega.");
      return;
    }
  }

  if (analiseIA) exibirAnaliseIA(analiseIA);
  else analiseIA = await validarComIA();
  submissoesHistorico.unshift({
    submissaoId,
    desafioId: d.id,
    titulo: d.titulo,
    url,
    resumo: textoInput?.value || "",
    codigo: obterTalentoAtivo()?.codigo || "TALENTO-#087",
    trilhaId: d.trilhaId,
    status: apiOnline ? "Pendente" : (analiseIA.score >= 75 ? "Pré-validado por IA" : "Pendente"),
    xp: d.xpRecompensa,
    scoreIA: analiseIA.score,
    feedbackIA: analiseIA.feedback,
    fonteIA: analiseIA.fonte || "critérios"
  });
  salvarEstado();
  renderEntregasRecrutador();

  if (urlInput) urlInput.value = "";
  if (textoInput) textoInput.value = "";

  await carregarPerfilDoTalentoLogado();
  await carregarMinhasEntregas();
  renderTudo();
  mostrarToast(`Entrega do desafio ${d.id} enviada (pré-validação IA ${analiseIA.score}/100). O XP entra no perfil depois da validação.`);
}

function renderVagas() {
  const container = document.getElementById("vagas");
  if (!container) return;

  const busca = (document.getElementById("busca-vaga")?.value || "").toLowerCase();
  const cidade = document.getElementById("filtro-cidade")?.value || "";
  const modal = document.getElementById("filtro-modal")?.value || "";

  const filtradas = DATA.vagas.filter((v) => {
    const competencias = (v.competenciasExigidas || []).map((c) => c.nome).join(" ");
    const matchTexto = !busca || `${v.titulo} ${v.empresa} ${competencias}`.toLowerCase().includes(busca);
    const matchCidade = !cidade || v.municipio.toLowerCase().includes(cidade.toLowerCase());
    const matchModal = !modal || v.modalidade.toLowerCase() === modal.toLowerCase();
    return matchTexto && matchCidade && matchModal;
  });

  const perfilTalento = sessaoAtual && sessaoAtual.role === "talento" ? obterTalentoAtivo() : null;
  if (perfilTalento) {
    filtradas.sort((a, b) => aderenciaVaga(perfilTalento, b) - aderenciaVaga(perfilTalento, a));
  }
  const contagem = document.getElementById("vagas-contagem");
  if (contagem) {
    contagem.innerHTML = `<strong>${filtradas.length} oportunidades</strong> ${cidade ? `em ${cidade}` : "em todas as cidades"}`;
  }

  container.innerHTML = filtradas.length
    ? filtradas
        .map((v, idx) => {
          const det = detalhesDaVaga(v);
          const pct = perfilTalento ? aderenciaVaga(perfilTalento, v) : null;
          const jaCandidatou = (MINHAS_CANDIDATURAS || []).some((c) => c.vagaId === v.id);
          return `
            <div class="surface-card${jaCandidatou ? " vaga-candidatada" : ""}">
              <div class="card-top-row">
                <span class="muted-sm"><strong>${escaparHtml(v.empresa || "Empresa")}</strong></span>
                ${jaCandidatou
                  ? '<span class="pill-outline">✓ já me candidatei</span>'
                  : perfilTalento
                    ? `<span class="pill-green-soft">${idx === 0 ? "★ Mais combina · " : ""}${fmtPct(pct)}% de aderência</span>`
                    : '<span class="pill-green-soft">Vaga disponível</span>'}
              </div>
              <h3 style="margin:10px 0 4px;font-size:18px">${escaparHtml(v.titulo)}</h3>
              <p class="muted-sm" style="margin:0 0 10px">${escaparHtml(v.municipio)} · ${escaparHtml(v.modalidade)} · ${escaparHtml(v.status)}</p>
              <p class="muted-sm">${escaparHtml(det.descricao)}</p>
              <div class="chip-row">
                ${det.tags.map((t) => `<span class="chip-blue">${escaparHtml(t)}</span>`).join("")}
              </div>
              <div class="card-bottom-line">
                <button class="btn-outline-sm" onclick="verVagaModal(${v.id})">Ver requisitos</button>
                ${jaCandidatou
                  ? '<button class="btn-outline-sm" disabled style="opacity:.5;cursor:default">Candidatura em análise</button>'
                  : perfilTalento
                    ? `<button class="btn-primary-sm" onclick="candidatarVaga(${v.id})">Candidatar-me →</button>`
                    : `<button class="btn-primary-sm" onclick="${sessaoAtual ? "abrirModalLogin('talento')" : "abrirModalCadastro()"}">${sessaoAtual ? "Entrar como talento" : "Cadastrar-se para candidatar"} →</button>`}
              </div>
            </div>
          `;
        })
        .join("")
    : `<div class="surface-card"><p class="muted">Nenhuma vaga encontrada com os filtros selecionados.</p></div>`;
}

function detalhesDaVaga(vaga) {
  const demo = VAGA_DETALHE[vaga.id] || {};
  const requisitos = Array.isArray(vaga.competenciasExigidas) && vaga.competenciasExigidas.length
    ? vaga.competenciasExigidas.map((item) => [item.nome, Number(item.peso) || 0])
    : Array.isArray(demo.requisitos) ? demo.requisitos : [];
  return {
    descricao: vaga.descricao || demo.descricao || "Descrição não informada pela empresa.",
    requisitos,
    tags: requisitos.length ? requisitos.map(([nome]) => nome) : (demo.tags || [])
  };
}

function valorDetalheVaga(valor) {
  return valor ? escaparHtml(valor) : "Não informado";
}

function verVagaModal(vagaId) {
  const v = DATA.vagas.find((x) => x.id === vagaId);
  if (!v) return;
  const det = detalhesDaVaga(v);

  abrirModal(`
    <span class="pill-green-soft">VAGA #${v.id} · TRIAGEM ÀS CEGAS</span>
    <h2 style="margin:10px 0 4px">${escaparHtml(v.titulo)}</h2>
    <p class="muted">${valorDetalheVaga(v.empresa)} · ${escaparHtml(v.municipio)} · ${escaparHtml(v.modalidade)}</p>
    <p style="margin:14px 0">${escaparHtml(det.descricao)}</p>
    <h4>Competências exigidas</h4>
    ${det.requisitos.length
      ? det.requisitos.map(([nome, peso]) => {
          const pesoSeguro = Math.max(0, Math.min(100, Number(peso) || 0));
          return `<div class="bar-row"><span>${escaparHtml(nome)}</span><div class="progress-track"><div class="progress-fill" style="width:${pesoSeguro}%"></div></div><strong>peso ${pesoSeguro}</strong></div>`;
        }).join("")
      : '<p class="muted-sm">Nenhuma competência exigida foi informada.</p>'}
    <div class="surface-card" style="margin-top:14px">
      <p><strong>Faixa salarial:</strong> ${valorDetalheVaga(v.faixaSalarial)}</p>
      <p><strong>Contrato:</strong> ${valorDetalheVaga(v.tipoContrato)}</p>
      <p><strong>Jornada:</strong> ${valorDetalheVaga(v.jornada)}</p>
      <p><strong>Benefícios:</strong> ${valorDetalheVaga(v.beneficios)}</p>
      <p><strong>Prazo de candidatura:</strong> ${valorDetalheVaga(v.prazoCandidatura)}</p>
    </div>
    <p class="muted-sm" style="margin-top:10px">Skill Match: média das proficiências validadas do talento.</p>
    <div style="display:flex;gap:10px;margin-top:18px">
      ${(MINHAS_CANDIDATURAS || []).some((c) => c.vagaId === v.id)
        ? '<button class="btn-primary-sm" disabled style="opacity:.6;cursor:default">Candidatura já enviada</button>'
        : sessaoAtual && sessaoAtual.role === "talento"
          ? `<button class="btn-primary-sm" onclick="fecharModal(); candidatarVaga(${v.id})">Candidatar-me agora</button>`
          : `<button class="btn-primary-sm" onclick="fecharModal(); ${sessaoAtual ? "abrirModalLogin('talento')" : "abrirModalCadastro()"}">${sessaoAtual ? "Entrar como talento" : "Criar conta para candidatar"}</button>`}
    </div>
  `);
}

function verDetalhesVagaAdmin(vagaId) {
  const vaga = DATA.vagas.find((item) => Number(item.id) === Number(vagaId));
  if (!vaga) return;
  const det = detalhesDaVaga(vaga);
  abrirModal(`
    <span class="pill-green-soft">VAGA #${Number(vaga.id)}</span>
    <h2 style="margin:10px 0 4px">${escaparHtml(vaga.titulo)}</h2>
    <p class="muted">${valorDetalheVaga(vaga.empresa)} · ${escaparHtml(vaga.municipio)} · ${escaparHtml(vaga.modalidade)} · ${escaparHtml(vaga.status)}</p>
    <p style="margin:14px 0">${escaparHtml(det.descricao)}</p>
    <h4>Competências exigidas</h4>
    ${det.requisitos.length
      ? det.requisitos.map(([nome, peso]) => `<p>${escaparHtml(nome)} · peso ${Math.max(0, Math.min(100, Number(peso) || 0))}</p>`).join("")
      : '<p class="muted-sm">Nenhuma competência exigida foi informada.</p>'}
    <div class="surface-card" style="margin-top:14px">
      <p><strong>Faixa salarial:</strong> ${valorDetalheVaga(vaga.faixaSalarial)}</p>
      <p><strong>Contrato:</strong> ${valorDetalheVaga(vaga.tipoContrato)}</p>
      <p><strong>Jornada:</strong> ${valorDetalheVaga(vaga.jornada)}</p>
      <p><strong>Benefícios:</strong> ${valorDetalheVaga(vaga.beneficios)}</p>
      <p><strong>Prazo de candidatura:</strong> ${valorDetalheVaga(vaga.prazoCandidatura)}</p>
    </div>
  `);
}

async function carregarMinhasCandidaturas() {
  if (!sessaoAtual || sessaoAtual.role !== "talento" || !apiOnline) {
    MINHAS_CANDIDATURAS = [];
    return;
  }
  try {
    const resp = await apiFetch("/api/candidaturas");
    if (!resp.ok) return;
    const lista = await resp.json();
    MINHAS_CANDIDATURAS = Array.isArray(lista) ? lista : [];
    renderCandidaturas();
  } catch (_) {}
}

async function enviarCandidatura(vagaId) {
  if (!sessaoAtual || sessaoAtual.role !== "talento") {
    if (sessaoAtual) abrirModalLogin("talento");
    else abrirModalCadastro();
    return;
  }
  try {
    const resp = await apiFetch("/api/candidaturas", {
      method: "POST",
      body: JSON.stringify({ vagaId })
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(d.erro || "Não foi possível registrar a candidatura.");
    mostrarToast(d.mensagem || "Candidatura enviada.");
    await carregarMinhasCandidaturas();
    if (typeof renderVagas === "function") renderVagas();
    if (typeof renderVagasTalento === "function") renderVagasTalento();
  } catch (e) {
    mostrarToast(e.message);
  }
}

function candidatarVaga(vagaId) {
  if (!sessaoAtual || sessaoAtual.role !== "talento") {
    if (sessaoAtual) abrirModalLogin("talento");
    else abrirModalCadastro();
    return;
  }
  if (sessaoAtual && sessaoAtual.role === "talento" && apiOnline) {
    if ((MINHAS_CANDIDATURAS || []).some((c) => c.vagaId === vagaId)) {
      mostrarToast("Você já se candidatou a esta vaga: ela está em Candidaturas.");
      return;
    }
    MINHAS_CANDIDATURAS.push({ vagaId, status: "EM_ANALISE" });
    if (typeof renderVagas === "function") renderVagas();
    if (typeof renderVagasTalento === "function") renderVagasTalento();
    enviarCandidatura(vagaId);
    return;
  }
  const v = DATA.vagas.find((x) => x.id === vagaId);
  const ativo = obterTalentoAtivo();
  if (!ativo) return;
  const jaCandidatado = entrevistas.some(
    (e) => e.codigo === ativo.codigo && (e.vagaId === vagaId || String(e.vaga || "").startsWith(`Vaga ${vagaId} `))
  );
  if (jaCandidatado) {
    mostrarToast(`Você já se candidatou a esta vaga: ela está em Candidaturas.`);
    return;
  }
  entrevistas.unshift({
    codigo: ativo.codigo,
    nomeDesbloqueado: null,
    vagaId,
    vaga: v ? v.titulo : "Oportunidade",
    status: "Em Triagem às Cegas",
    observacao: "Sua candidatura foi registrada. Acompanhe as atualizações por aqui."
  });
  renderCandidaturas();
  renderKanban();
  salvarEstado();
  mostrarToast(`Candidatura de ${ativo.codigo} registrada para a Vaga ${vagaId}!`);
  navegar("candidaturas-sec");
}

const ROTULO_STATUS_CANDIDATURA = {
  EM_ANALISE: "Em triagem",
  ENTREVISTA_SOLICITADA: "Entrevista solicitada",
  ENTREVISTA_MARCADA: "Entrevista marcada",
  APROVADA: "Aprovada",
  RECUSADA: "Não aprovada"
};

function renderCandidaturas() {
  const el = document.getElementById("candidaturas");
  if (!el) return;

  const ativo = obterTalentoAtivo();
  const logadoTalento = !!(sessaoAtual && sessaoAtual.role === "talento");
  const minhasCandidaturas = logadoTalento
    ? (MINHAS_CANDIDATURAS || []).map((c) => ({
        codigo: ativo ? ativo.codigo : "",
        vagaId: c.vagaId,
        vaga: c.vaga || DATA.vagas.find((v) => Number(v.id) === Number(c.vagaId))?.titulo || "Oportunidade",
        empresa: c.empresa || "",
        municipio: c.municipio || c.cidade || "",
        modalidade: c.modalidade || "",
        status: ROTULO_STATUS_CANDIDATURA[c.status] || c.status || "Em triagem",
        entrevista: c.entrevista || null,
        observacao: c.entrevista
          ? `Entrevista marcada para ${new Date(c.entrevista).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" })}.`
          : c.status === "ENTREVISTA_MARCADA"
          ? "Entrevista confirmada pelo recrutador; o horário será atualizado aqui."
          : c.status === "ENTREVISTA_SOLICITADA"
            ? "Entrevista solicitada pelo recrutador: o horário aparece aqui quando for confirmado."
            : c.status === "APROVADA"
              ? "Você foi aprovado(a) nesta vaga."
              : c.status === "RECUSADA"
                ? "Não seguiu nesta vaga. Seu perfil continua disponível para outras."
                : "Sua candidatura está em análise pela empresa."
      }))
    : (ativo ? entrevistas.filter((item) => item.codigo === ativo.codigo) : []);

  if (!minhasCandidaturas.length) {
    el.innerHTML = `
      <div class="surface-card">
        <p class="muted" style="margin:0">
          Você (${ativo ? ativo.codigo : "Talento"}) ainda não possui candidaturas registradas. Explore as vagas disponíveis para se candidatar.
        </p>
      </div>
    `;
    return;
  }

  el.innerHTML = minhasCandidaturas
    .map(
      (item) => `
      <div class="surface-card candidatura-card" style="margin-bottom:14px">
        <div class="card-top-row">
          <div>
            <h3 style="margin:4px 0">${escaparHtml(item.vaga || "Oportunidade")}</h3>
            <p class="muted-sm candidatura-local" style="margin:4px 0 0">${[item.empresa, item.municipio, item.modalidade].filter(Boolean).map(escaparHtml).join(" · ")}</p>
          </div>
          <span class="pill-blue-soft">${escaparHtml(item.status)}</span>
        </div>
        <p class="muted-sm" style="margin:8px 0 0">${escaparHtml(item.observacao)}</p>
      </div>
    `
    )
    .join("");
}

function renderRanking() {
  const cidadeFiltro = document.getElementById("filtro-cidade-ranking")?.value || "";
  let lista = obterRankingOrdenado();
  if (cidadeFiltro) {
    lista = lista.filter((t) => t.municipio.toLowerCase().includes(cidadeFiltro.toLowerCase()));
  }

  const montarTabela = (itens, limite) => `
    <div class="ranking-table-scroll" role="region" aria-label="Ranking da vaga" tabindex="0"><table>
      <thead>
        <tr>
          <th>Posição</th>
          <th>Perfil anônimo</th>
          <th>Cidade</th>
          <th>XP</th>
          <th>Trilhas concluídas</th>
          <th>Skill Match</th>
          <th>Aderência à vaga</th>
          <th>Ação</th>
        </tr>
      </thead>
      <tbody>
        ${itens
          .slice(0, limite)
          .map(
            (t, idx) => `
          <tr class="${idx < 3 ? "top-row" : ""}">
            <td><strong>#${idx + 1}</strong></td>
            <td>
              <strong>${t.codigo}</strong><br />
              <small class="muted">${(t.competencias || []).map((c) => c.nome).join(" · ")}</small>
              ${t.ia && t.ia.recomendacao ? `<br /><small class="muted">🤖 ${escaparHtml(t.ia.recomendacao)}</small>` : ""}
            </td>
            <td>${t.municipio}, ${t.estado || "RS"}</td>
            <td>${t.xp} XP</td>
            <td><strong>${t.trilhasConcluidas || 0}</strong> de ${(DATA.trilhas || []).length} trilhas</td>
            <td><strong class="xp-green-text">${fmtPct(t.match)}%</strong></td>
            <td><strong>${fmtPct(aderenciaVaga(t, DATA.vagas.find((v) => v.id === vagaRankingId) || DATA.vagas[0]))}%</strong></td>
            <td><div class="ranking-actions">${t.id
              ? `<button class="btn-outline-sm" aria-label="Ver competências, trilhas, desafios e recomendações da IA" onclick="abrirDetalhesCandidato(${vagaRankingId}, ${Number(t.id)})">Ver competências, trilhas e IA</button>`
              : ""}<button class="btn-primary-sm" onclick="solicitarEntrevista('${t.codigo}', ${t.id || 0})">Solicitar Entrevista →</button></div></td>
          </tr>
        `
          )
          .join("")}
      </tbody>
    </table></div>
    <p class="muted-sm" style="margin-top:12px">
      Triagem às cegas: o recrutador vê só código, cidade, XP, trilhas e Skill Match. Exibindo ${Math.min(limite, itens.length)} de ${itens.length} perfis anônimos.
    </p>
  `;

  const resumoEl = document.getElementById("ranking-resumo");
  if (resumoEl) {
    const perfisSemCandidatura = lista.filter((talento) => !talento.candidatou);
    resumoEl.innerHTML = perfisSemCandidatura.length
      ? montarTabela(perfisSemCandidatura, 5)
      : '<p class="muted-sm">Os perfis ranqueados já estão listados nas candidaturas recebidas.</p>';
  }

  const completoEl = document.getElementById("ranking");
  if (completoEl) completoEl.innerHTML = montarTabela(lista, Math.max(25, Math.min(30, lista.length)));
}

async function solicitarEntrevista(codigo, talentoId = 0) {
  const talento = DATA.talentos.find((t) => t.codigo === codigo);
  let nomeLiberado = talento ? talento.nome : "Talento Demonstrativo";

  if (apiOnline) {
    try {
      const resp = await apiFetch("/api/recrutamento/solicitar-entrevista", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ vagaId: vagaRankingId, talentoCodigo: codigo, talentoId })
      });
      if (resp.ok) {
        const json = await resp.json();
        if (json.nomeCompleto) nomeLiberado = json.nomeCompleto;
        CONTATOS_REAIS[codigo] = { email: json.email || "", telefone: json.telefone || "" };
      }
    } catch (_) {}
  }

  const vagaEscolhida = DATA.vagas.find((v) => Number(v.id) === Number(vagaRankingId)) || {};
  if (!entrevistas.some((e) => e.codigo === codigo && String(e.vagaId) === String(vagaRankingId))) {
    entrevistas.unshift({
      codigo, vagaId: Number(vagaRankingId), talentoId: Number(talentoId) || null,
      nomeDesbloqueado: nomeLiberado,
      vaga: vagaEscolhida.titulo || `Vaga ${vagaRankingId}`,
      status: "Aguardando agendamento",
      observacao: `Identidade desbloqueada após solicitação de entrevista: ${nomeLiberado}`
    });
  }

  const statEnt = document.getElementById("stat-entrevistas");
  if (statEnt) statEnt.textContent = String(entrevistas.length);
  const funilEnt = document.getElementById("funil-ent");
  if (funilEnt) funilEnt.textContent = String(entrevistas.length);

  salvarEstado();
  renderKanban();
  renderCandidaturas();
  mostrarToast(`Entrevista solicitada para ${codigo}! Identidade desbloqueada: ${nomeLiberado}.`);
  trocarAbaRecrutador("entrevistas");
}

function contatoTalento(codigo) {
  if (sessaoAtual && sessaoAtual.role === "talento" && PERFIL_PROPRIO.codigo === codigo) {
    return { email: PERFIL_PROPRIO.email || sessaoAtual.usuario || "", telefone: PERFIL_PROPRIO.telefone || "" };
  }
  if (CONTATOS_REAIS[codigo]) return CONTATOS_REAIS[codigo];
  const talento = DATA.talentos.find((x) => x.codigo === codigo);
  if (!talento) return { email: "", telefone: "" };
  return { email: talento.email || "", telefone: talento.telefone || "" };
}

async function agendarRapido(codigo, vaga, dias, hora) {
  const d = new Date();
  d.setDate(d.getDate() + dias);
  d.setHours(hora, 0, 0, 0);
  const item = entrevistas.find((e) => e.codigo === codigo && (String(e.vagaId) === String(vaga) || e.vaga === vaga))
    || entrevistas.find((e) => e.codigo === codigo);
  if (!item) return;
  const vid = item.vagaId || vaga;
  const tid = talentoDaEntrevista(item);
  if (apiOnline && vid && tid) {
    try {
      const resp = await apiFetch("/api/candidaturas/entrevista/agendar", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ vagaId: Number(vid), talentoId: Number(tid), dataHora: d.toISOString() })
      });
      if (!resp.ok) {
        const e = await resp.json().catch(() => ({}));
        mostrarToast(e.erro || "Não foi possível agendar a entrevista.");
        return;
      }
    } catch (_) {
      mostrarToast("Sem conexão com o servidor: a entrevista não foi agendada.");
      return;
    }
  }
  item.status = "Entrevista Confirmada";
  item.agendamento = d.toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });
  salvarEstado();
  renderKanban();
  mostrarToast(`Entrevista de ${codigo} agendada para ${item.agendamento}.`);
  await carregarCandidaturasRecebidas();
  await carregarCandidaturasRecebidasAdmin();
}

function agendarPersonalizado(codigo, vaga, uid) {
  const diaOffset = Number(document.getElementById(`dia-${uid}`)?.value || 0);
  const hora = Number(document.getElementById(`hora-${uid}`)?.value || 14);
  agendarRapido(codigo, vaga, diaOffset, hora);
}

function gerarOpcoesDiasFuturos() {
  const opts = [];
  for (let i = 0; i < 7; i++) {
    const d = new Date();
    d.setDate(d.getDate() + i);
    const rotulo = i === 0 ? "Hoje" : i === 1 ? "Amanhã" : d.toLocaleDateString("pt-BR", { weekday: "short", day: "2-digit", month: "2-digit" });
    opts.push(`<option value="${i}">${rotulo}</option>`);
  }
  return opts.join("");
}

async function decidirCandidato(codigo, vaga, aprovado, talentoId) {
  const item = entrevistas.find((e) => e.codigo === codigo && (String(e.vagaId) === String(vaga) || e.vaga === vaga));
  if (!item) return;
  if (apiOnline) {
    const tid = talentoId || talentoDaEntrevista(item);
    const vid = item.vagaId || vaga;
    if (tid && vid) {
      try {
        const resp = await apiFetch("/api/candidaturas/decisao", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ vagaId: Number(vid), talentoId: Number(tid),
                                 decisao: aprovado ? "APROVADA" : "RECUSADA" })
        });
        if (!resp.ok) {
          const d = await resp.json().catch(() => ({}));
          mostrarToast(d.erro || "Não foi possível registrar a decisão.");
          return;
        }
      } catch (_) {
        mostrarToast("Sem conexão com o servidor: a decisão não foi registrada.");
        return;
      }
    }
  }
  item.status = "Concluída / Contratada";
  item.decisao = aprovado ? "Aprovado" : "Não aprovado";
  salvarEstado();
  renderKanban();
  mostrarToast(aprovado ? `${codigo} aprovado(a) para a vaga.` : `${codigo} não aprovado(a) nesta vaga.`);
  await carregarCandidaturasRecebidas();
  await carregarCandidaturasRecebidasAdmin();
  if (document.getElementById("rtab-triagem") && !document.getElementById("rtab-triagem").classList.contains("hidden")) renderRanking();
}

function entrevistaLiberada(item) {
  return item.status === "Aguardando agendamento"
    || !!item.agendamento
    || item.status === "Entrevista Confirmada"
    || item.status === "Concluída / Contratada";
}

function talentoDaEntrevista(item) {
  const cand = (CANDIDATURAS_RECEBIDAS || []).flatMap((b) => b.lista || [])
    .find((c) => Number(c.vaga?.id ?? c.vagaId) === Number(item?.vagaId) && c.codigo === item?.codigo);
  if (cand && cand.talentoId) return Number(cand.talentoId);
  if (item && Number(item.talentoId) > 0) return Number(item.talentoId);
  const porCodigo = DATA.talentos.find((t) => t.codigo === item?.codigo);
  return porCodigo ? Number(porCodigo.id) : 0;
}

function nomeVisivelEntrevista(item) {
  if (!entrevistaLiberada(item)) return "Identidade Protegida";
  const nome = item.nomeDesbloqueado && item.nomeDesbloqueado !== item.codigo ? item.nomeDesbloqueado : "";
  return nome ? escaparHtml(nome) : "Candidato(a) — nome não informado no cadastro";
}

function renderKanban() {
  const el = document.getElementById("kanban");
  if (!el) return;

  const colunas = {
    "Aguardando agendamento": [],
    "Entrevista Confirmada": [],
    "Concluída / Contratada": []
  };

  entrevistas.forEach((e) => {
    if (!colunas[e.status]) return;
    colunas[e.status].push(e);
  });

  el.innerHTML = Object.entries(colunas)
    .map(
      ([titulo, itens]) => `
      <div class="kanban-col">
        <div class="card-top-row">
          <strong>${titulo}</strong>
          <span class="scale-pill">${String(itens.length).padStart(2, "0")}</span>
        </div>
        ${
          itens.length
            ? itens
                .map((item, idx) => {
                  const uid = `${item.codigo}-${idx}`.replace(/[^a-zA-Z0-9]/g, "");
                  const talentoId = Number(item.talentoId || talentoDaEntrevista(item));
                  return `
              <div class="kanban-card">
                <span class="kicker-green">${item.codigo}</span>
                <h4 style="margin:4px 0">${nomeVisivelEntrevista(item)}</h4>
                <p class="muted-sm" style="margin:0 0 8px">${item.vaga}</p>
                <small class="muted">${item.observacao}</small>
                ${item.vagaId && talentoId ? `<button class="btn-outline-sm" style="margin-top:8px" onclick="abrirDetalhesCandidato(${Number(item.vagaId)}, ${talentoId})">Ver dados da candidatura</button>` : ""}
                ${
                  (() => {
                    if (!entrevistaLiberada(item)) return "";
                    const c = contatoTalento(item.codigo);
                    const linhas = [];
                    if (c.email) linhas.push("📧 " + escaparHtml(c.email));
                    if (c.telefone) linhas.push("📱 " + escaparHtml(c.telefone));
                    return linhas.length ? `<p class="muted-sm" style="margin-top:8px">${linhas.join("<br>")}</p>` : "";
                  })()
                }
                ${item.agendamento ? `<p class="pill-green-soft" style="margin-top:8px">🗓 ${item.agendamento}</p>` : ""}
                ${item.decisao ? `<p class="muted-sm" style="margin-top:8px"><strong>Decisão: ${item.decisao}</strong></p>` : ""}
                ${
                  titulo === "Aguardando agendamento"
                    ? `<div class="custom-scheduler-box">
                        <span class="muted-caps">AGENDAR ENTREVISTA</span>
                        <div class="quick-slots-row">
                          <button class="btn-primary-sm" onclick="agendarRapido('${item.codigo}', '${item.vagaId || item.vaga}', 0, 14)">Hoje 14:00</button>
                          <button class="btn-outline-sm" onclick="agendarRapido('${item.codigo}', '${item.vagaId || item.vaga}', 1, 10)">Amanhã 10:00</button>
                          <button class="btn-outline-sm" onclick="agendarRapido('${item.codigo}', '${item.vagaId || item.vaga}', 1, 15)">Amanhã 15:00</button>
                        </div>
                        <div class="custom-datetime-grid">
                          <select id="dia-${uid}" aria-label="Escolher dia">${gerarOpcoesDiasFuturos()}</select>
                          <select id="hora-${uid}" aria-label="Escolher horário">
                            <option value="9">09:00</option>
                            <option value="10">10:00</option>
                            <option value="11">11:00</option>
                            <option value="14" selected>14:00</option>
                            <option value="15">15:00</option>
                            <option value="16">16:00</option>
                            <option value="17">17:00</option>
                          </select>
                          <button class="btn-outline-sm" onclick="agendarPersonalizado('${item.codigo}', '${item.vagaId || item.vaga}', '${uid}')">OK</button>
                        </div>
                      </div>`
                    : ""
                }
                ${
                  titulo === "Entrevista Confirmada"
                    ? `<div style="margin-top:10px;display:flex;gap:8px;flex-wrap:wrap">
                        <button class="btn-primary-sm" onclick="decidirCandidato('${item.codigo}', '${item.vagaId || item.vaga}', true, ${item.talentoId || 0})">Aprovar candidato</button>
                        <button class="btn-outline-sm" onclick="decidirCandidato('${item.codigo}', '${item.vagaId || item.vaga}', false, ${item.talentoId || 0})">Não aprovado</button>
                      </div>`
                    : ""
                }
              </div>
            `;
                })
                .join("")
            : `<p class="muted-sm" style="margin-top:14px">Nenhum candidato nesta etapa.</p>`
        }
      </div>
    `
    )
    .join("");
}

function adicionarCompetenciaVaga() {
  const container = document.getElementById("nv-competencias");
  if (!container) return;
  const linha = document.createElement("div");
  linha.className = "nova-competencia-row";
  linha.style.cssText = "display:flex;gap:8px;margin-bottom:8px;align-items:center";
  linha.innerHTML = `
    <input class="nv-competencia-nome" maxlength="100" aria-label="Nome da competência" placeholder="Ex.: Análise de dados" />
    <input class="nv-competencia-peso" type="number" min="1" max="100" value="50" aria-label="Peso da competência" style="max-width:100px" />
    <button type="button" class="btn-outline-sm" onclick="this.parentElement.remove()">Remover</button>
  `;
  container.appendChild(linha);
}

async function publicarVaga() {
  const titulo = document.getElementById("nv-titulo")?.value.trim();
  const empresa = sessaoAtual?.empresa || sessaoAtual?.nomeEmpresa || "Empresa";
  const cidade = document.getElementById("nv-cidade")?.value.trim();
  const modalidade = document.getElementById("nv-modal")?.value || "híbrido";
  const descricao = document.getElementById("nv-descricao")?.value.trim();
  const competenciasExigidas = Array.from(document.querySelectorAll("#nv-competencias .nova-competencia-row"))
    .map((linha) => ({
      nome: linha.querySelector(".nv-competencia-nome")?.value.trim() || "",
      peso: Number(linha.querySelector(".nv-competencia-peso")?.value)
    }))
    .filter((competencia) => competencia.nome);
  const faixaSalarial = document.getElementById("nv-salario")?.value.trim() || null;
  const tipoContrato = document.getElementById("nv-contrato")?.value.trim() || null;
  const jornada = document.getElementById("nv-jornada")?.value.trim() || null;
  const beneficios = document.getElementById("nv-beneficios")?.value.trim() || null;
  const prazoCandidatura = document.getElementById("nv-prazo")?.value || null;

  if (!titulo || !cidade || !descricao || !competenciasExigidas.length) {
    mostrarToast("Informe título, cidade, descrição e ao menos uma competência exigida.");
    return;
  }
  if (competenciasExigidas.some((competencia) => !Number.isInteger(competencia.peso) || competencia.peso < 1 || competencia.peso > 100)) {
    mostrarToast("Informe um peso entre 1 e 100 para cada competência.");
    return;
  }

  if (apiOnline) {
    try {
      const resp = await apiFetch("/api/vagas", {
        method: "POST",
        body: JSON.stringify({
          titulo, municipio: cidade, modalidade, descricao, competenciasExigidas,
          faixaSalarial, tipoContrato, jornada, beneficios, prazoCandidatura
        })
      });
      const dados = await resp.json().catch(() => ({}));
      if (!resp.ok) throw new Error(dados.erro || dados.message || "Não foi possível publicar a vaga.");
      DATA.vagas.push(dados);
      vagaRankingId = Number(dados.id);
      atualizarSeletorVagasRanking();
      renderVagas();
      renderVagasTalento();
      mostrarToast(`Vaga "${dados.titulo}" publicada para ${dados.empresa}.`);
      trocarAbaRecrutador("triagem");
      carregarRankingDaApi();
      return;
    } catch (error) {
      mostrarToast(error.message || "Não foi possível publicar a vaga.");
      return;
    }
  }

  const novoId = Math.max(...DATA.vagas.map((v) => v.id)) + 1;
  DATA.vagas.push({
    id: novoId, titulo, empresa, municipio: cidade, modalidade, status: "ativa",
    descricao, competenciasExigidas, faixaSalarial, tipoContrato, jornada, beneficios, prazoCandidatura
  });

  renderVagas();
  popularSeletorTalentosPorEstado(estadoSelecionadoTalento);
  renderVagasTalento();
  mostrarToast(`Vaga "${titulo}" publicada com sucesso (ID #${novoId})!`);
  trocarAbaRecrutador("triagem");
}

let ultimaSenhaTemporaria = "";

async function carregarUsuariosAdmin() {
  const corpo = document.getElementById("admin-usuarios");
  if (!corpo) return;
  if (!apiOnline) {
    corpo.innerHTML = '<tr><td colspan="7" class="muted-sm">O painel do admin precisa da API online (rode testar.bat ou o back Java).</td></tr>';
    return;
  }
  try {
    const resp = await apiFetch("/api/admin/usuarios");
    if (!resp.ok) throw new Error("falha");
    const lista = await resp.json();
    corpo.innerHTML = lista.map((u) => {
      const acao = u.papel === "ADMIN" && u.id === (sessaoAtual && sessaoAtual.usuarioId)
        ? '<span class="muted-sm">sua conta</span>'
        : (u.exclusaoSolicitada
            ? `<button class="btn-outline-sm" style="border-color:#b91c1c;color:#f87171" onclick="eliminarContaAdmin(${u.id})">Eliminar definitivamente</button>`
            : `<button class="btn-outline-sm" onclick="alternarAtivoUsuario(${u.id}, ${u.ativo ? "false" : "true"})">${u.ativo ? "Desativar" : "Ativar"}</button>`);
      const olho = u.talentoId
        ? `<button class="btn-outline-sm" title="Ver perfil completo" onclick="verPerfilModeracao(${u.talentoId})">👁</button> `
        : "";
      return `<tr>
        <td><strong>${escaparHtml(u.nomeExibicao || u.email)}</strong><br><span class="muted-sm">${escaparHtml(u.email)}</span></td>
        <td>${escaparHtml(u.papel)}${u.empresa ? '<br><span class="muted-sm">' + escaparHtml(u.empresa) + "</span>" : ""}</td>
        <td>${u.telefone || u.emailContato ? escaparHtml(u.telefone || "") + (u.telefone && u.emailContato ? "<br>" : "") + '<span class="muted-sm">' + escaparHtml(u.emailContato || "") + "</span>" : '<span class="muted-sm">—</span>'}</td>
        <td>${u.exclusaoSolicitada ? '<span class="pill-outline" style="border-color:#b91c1c;color:#f87171">exclusão pedida</span>' : u.ativo ? '<span class="pill-green-soft">ativo</span>' : '<span class="muted-sm">inativo</span>'}</td>
        <td>${u.trocarSenha ? "senha temporária" : "—"}</td>
        <td>${u.novidades === "ACEITO"
          ? '<span class="pill-green-soft" title="Aceitou receber novidades por e-mail">aceita</span>'
          : u.novidades === "RECUSADO"
            ? '<span class="pill-outline" title="Recusou receber novidades">recusou</span>'
            : '<span class="muted-sm">não escolheu</span>'}</td>
        <td><div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center">${olho}${acao}</div></td>
      </tr>`;
    }).join("");
  } catch (e) {
    corpo.innerHTML = '<tr><td colspan="7" class="muted-sm">Não foi possível carregar os usuários.</td></tr>';
  }
}

function escaparHtml(texto) {
  return String(texto == null ? "" : texto).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function formatarCnpj(campo) {
  const digitos = String(campo.value || "").replace(/\D/g, "").slice(0, 14);
  campo.value = digitos
    .replace(/^(\d{2})(\d)/, "$1.$2")
    .replace(/^(\d{2}\.\d{3})(\d)/, "$1.$2")
    .replace(/^(\d{2}\.\d{3}\.\d{3})(\d)/, "$1/$2")
    .replace(/^(\d{2}\.\d{3}\.\d{3}\/\d{4})(\d{1,2})$/, "$1-$2");
}

function cnpjValido(valor) {
  const digitos = String(valor || "").replace(/\D/g, "");
  if (!/^\d{14}$/.test(digitos) || /^(\d)\1{13}$/.test(digitos)) return false;
  const calcular = (base, pesos) => {
    const soma = [...base].reduce((total, digito, indice) => total + Number(digito) * pesos[indice], 0);
    const resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  };
  const primeiro = calcular(digitos.slice(0, 12), [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]);
  const segundo = calcular(digitos.slice(0, 12) + primeiro, [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]);
  return digitos.endsWith(`${primeiro}${segundo}`);
}

function trocarAbaAdmin(aba) {
  document.querySelectorAll(".admin-tab-pane").forEach((painel) => painel.classList.add("hidden"));
  const painel = document.getElementById(`admin-tab-${aba}`);
  if (painel) painel.classList.remove("hidden");
  document.querySelectorAll(".admin-tabs [data-atab]").forEach((botao) => {
    botao.classList.toggle("ativo", botao.dataset.atab === aba);
  });
  if (aba === "candidaturas") carregarCandidaturasRecebidasAdmin();
  if (aba === "talentos") carregarModeracaoAdmin();
  if (aba === "vagas") carregarVagasAdmin();
  if (aba === "acessos") carregarUsuariosAdmin();
}

async function carregarVagasAdmin() {
  const alvo = document.getElementById("admin-vagas-lista");
  if (!alvo || !apiOnline) return;
  try {
    const resposta = await apiFetch("/api/vagas");
    const vagas = await resposta.json().catch(() => []);
    if (!resposta.ok) throw new Error("Não foi possível carregar as vagas.");
    const unicas = [...new Map((Array.isArray(vagas) ? vagas : []).map((vaga) => [Number(vaga.id), vaga])).values()];
    DATA.vagas = modoDemonstracao ? mesclarPorId(DATA.vagas, unicas) : unicas;
    alvo.innerHTML = unicas.length ? `<div class="vagas-cards-grid">${unicas.map((vaga) => `
      <article class="surface-card">
        <div class="card-top-row"><strong>${escaparHtml(vaga.empresa || "Empresa")}</strong><span class="pill-green-soft">${escaparHtml(vaga.status || "ativa")}</span></div>
        <h3>${escaparHtml(vaga.titulo)}</h3>
        <p class="muted-sm">${escaparHtml(vaga.municipio)} · ${escaparHtml(vaga.modalidade || "—")}</p>
        <p class="muted-sm">${escaparHtml(vaga.descricao || "Descrição não informada pela empresa.")}</p>
        <button class="btn-outline-sm" onclick="verDetalhesVagaAdmin(${Number(vaga.id)})">Ver detalhes da vaga</button>
      </article>`).join("")}</div>` : '<p class="muted-sm">Nenhuma vaga publicada.</p>';
  } catch (error) {
    alvo.innerHTML = `<p class="muted-sm">${escaparHtml(error.message)}</p>`;
  }
}

async function criarRecrutadorAdmin(event) {
  event.preventDefault();
  const empresa = (document.getElementById("admin-empresa")?.value || "").trim();
  const responsavel = (document.getElementById("admin-responsavel")?.value || "").trim();
  const email = (document.getElementById("admin-email")?.value || "").trim().toLowerCase();
  const emailContato = (document.getElementById("admin-email-contato")?.value || "").trim();
  const telefone = (document.getElementById("admin-telefone")?.value || "").trim();
  const cnpj = (document.getElementById("admin-cnpj")?.value || "").trim();
  const site = (document.getElementById("admin-site")?.value || "").trim();
  const saida = document.getElementById("admin-resultado");
  if (!empresa || !responsavel || !email) {
    if (saida) saida.innerHTML = '<span style="color:#f87171">Preencha empresa, responsável e e-mail.</span>';
    return;
  }
  if (!cnpjValido(cnpj)) {
    if (saida) saida.innerHTML = '<span style="color:#f87171">Informe um CNPJ válido, com 14 dígitos e verificadores corretos.</span>';
    document.getElementById("admin-cnpj")?.focus();
    return;
  }
  try {
    const resp = await apiFetch("/api/admin/recrutadores", {
      method: "POST",
      body: JSON.stringify({ nomeEmpresa: empresa, responsavel, email, emailContato, telefone, cnpj, site })
    });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) {
      const detalhes = dados.fields ? Object.values(dados.fields).join(" ") : "";
      throw new Error(dados.erro || dados.message || detalhes || "Não foi possível criar o recrutador.");
    }
    ultimaSenhaTemporaria = dados.senhaTemporaria;
    if (saida) {
      saida.innerHTML = `<div class="drawer-box" style="padding:12px">
        <strong>Recrutador criado.</strong><br>
        E-mail: <code>${escaparHtml(dados.email)}</code><br>
        Senha temporária: <code>${escaparHtml(dados.senhaTemporaria)}</code><br>
        ${dados.telefone ? "Telefone: " + escaparHtml(dados.telefone) + "<br>" : ""}
        ${dados.emailContato ? "Contato da vaga: " + escaparHtml(dados.emailContato) + "<br>" : ""}
        <span class="muted-sm">Entregue por canal privado. No primeiro acesso ele será obrigado a trocar a senha.</span>
      </div>`;
    }
    document.getElementById("admin-form-recrutador")?.reset();
    carregarUsuariosAdmin();
  } catch (e) {
    if (saida) saida.innerHTML = `<span style="color:#f87171">${escaparHtml(e.message)}</span>`;
  }
}

const FOTOS_MODERACAO = {};

function verFotoModal(nome, talentoId) {
  const foto = (talentoId != null ? FOTOS_MODERACAO[talentoId] : "") || window.__fotoModeracao || "";
  if (!foto) {
    abrirModal(`<h3 style="margin:0 0 8px">${escaparHtml(nome || "Foto do perfil")}</h3>
      <p class="muted-sm">Este talento ainda não enviou foto de perfil. Peça a ele para enviar em
      <strong>Meus dados → Foto de perfil</strong>.</p>`);
    return;
  }
  abrirModal(`<h3 style="margin:0 0 10px">${escaparHtml(nome || "Foto do perfil")}</h3>
    <img src="${escaparHtml(foto)}" alt="Foto do perfil" style="width:100%;max-width:420px;border-radius:12px;border:1px solid var(--border-strong)" />`);
}

async function eliminarContaAdmin(usuarioId) {
  if (!window.confirm("Eliminar esta conta definitivamente? Os dados anonimizados serão apagados.")) return;
  try {
    const resp = await apiFetch(`/api/admin/usuarios/${usuarioId}/eliminar`, { method: "PATCH" });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(d.erro || "Não foi possível eliminar a conta.");
    mostrarToast("Conta eliminada definitivamente.");
    carregarUsuariosAdmin();
  } catch (e) {
    mostrarToast(e.message);
  }
}

async function alternarAtivoUsuario(usuarioId, ativo) {
  try {
    const resp = await apiFetch(`/api/admin/usuarios/${usuarioId}`, {
      method: "PATCH",
      body: JSON.stringify({ ativo })
    });
    if (!resp.ok) {
      const dados = await resp.json().catch(() => ({}));
      mostrarToast(dados.erro || "Não foi possível alterar a conta.");
      return;
    }
    mostrarToast(ativo ? "Conta ativada." : "Conta desativada. Ela não consegue mais entrar.");
    carregarUsuariosAdmin();
  } catch (_) {}
}

function seloModeracao(status) {
  if (status === "APROVADO") return '<span class="pill-green-soft">aprovado</span>';
  if (status === "BLOQUEADO") return '<span class="pill-outline" style="border-color:#b91c1c;color:#f87171">bloqueado</span>';
  return '<span class="pill-outline">aguardando</span>';
}

async function carregarModeracaoAdmin() {
  const caixa = document.getElementById("admin-moderacao");
  if (!caixa) return;
  if (!apiOnline) {
    caixa.innerHTML = '<p class="muted-sm">A conferência de perfis precisa da API online.</p>';
    return;
  }
  try {
    const resp = await apiFetch("/api/moderacao/perfis");
    if (!resp.ok) throw new Error("falha");
    const todos = await resp.json();
    const lista = todos.filter((p) => p.statusModeracao !== "APROVADO");
    renderPerfisAprovadosAdmin(todos.filter((p) => p.statusModeracao === "APROVADO"));
    if (!lista.length) {
      caixa.innerHTML = '<p class="muted-sm">Nenhum perfil aguardando conferência.</p>';
      return;
    }
    caixa.innerHTML = lista.map((p) => {
      const cur = p.curriculo || {};
      FOTOS_MODERACAO[p.id] = p.fotoUrl || "";
      const foto = p.fotoUrl
        ? `<img src="${escaparHtml(p.fotoUrl)}" alt="Foto do perfil" style="width:64px;height:64px;border-radius:50%;object-fit:cover;border:1px solid #334155" onerror="this.style.display='none'" />`
        : '<div class="avatar-circle" style="width:64px;height:64px;font-size:20px">' + escaparHtml((p.nome || "T")[0] || "T") + "</div>";
      return `
      <div class="surface-card" style="margin-bottom:12px;padding:14px">
        <div style="display:flex;gap:14px;align-items:flex-start">
          ${foto}
          <div style="flex:1;min-width:0">
            <div class="card-top-row">
              <div>
                <strong>${escaparHtml(p.nome || "Sem nome")}</strong> · <span class="muted-sm">${escaparHtml(p.codigoAnonimo || "")}</span>
                <br><span class="muted-sm">${escaparHtml(p.email || "sem e-mail")}${p.telefone ? " · " + escaparHtml(p.telefone) : ""}</span>
                <br><span class="muted-sm">${escaparHtml([p.logradouro, p.numero, p.bairro, p.municipio, p.estado].filter(Boolean).join(", ") || "endereço não informado")}${p.cep ? " · CEP " + escaparHtml(p.cep) : ""}</span>
              </div>
              ${seloModeracao(p.statusModeracao)}
            </div>
            <p class="muted-sm" style="margin:8px 0 0">
              ${p.areaProfissional ? "Área: " + escaparHtml(p.areaProfissional) + " · " : ""}
              ${p.disponibilidade ? "Disponibilidade: " + escaparHtml(p.disponibilidade) + " · " : ""}
              XP ${p.xp || 0} · currículo ${p.percentualCurriculo || 0}% · ${(p.competencias || []).length} competência(s)
            </p>
            ${cur.tituloProfissional || cur.resumo ? `<p class="muted-sm" style="margin:8px 0 0"><strong>${escaparHtml(cur.tituloProfissional || "")}</strong> ${escaparHtml((cur.resumo || "").slice(0, 220))}</p>` : ""}
            ${p.motivoModeracao ? `<p class="muted-sm" style="margin:6px 0 0;color:#f87171">Motivo do bloqueio: ${escaparHtml(p.motivoModeracao)}</p>` : ""}
            <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:10px">
              <button class="btn-primary-sm" onclick="moderarPerfil(${p.id}, 'APROVADO')">Aprovar</button>
              <button class="btn-outline-sm" onclick="bloquearPerfil(${p.id})">Bloquear</button>
              <button class="btn-outline-sm" onclick="verPerfilModeracao(${p.id})">Ver perfil completo</button>
              ${p.fotoUrl ? `<button type="button" class="btn-outline-sm" onclick="verFotoModal('${escaparHtml(p.nome || "")}', ${p.id})">Ver foto</button>` : ""}
            </div>
          </div>
        </div>
      </div>`;
    }).join("");
  } catch (_) {
    caixa.innerHTML = '<p class="muted-sm">Não foi possível carregar a fila de perfis.</p>';
  }
}

function renderPerfisAprovadosAdmin(lista) {
  const caixa = document.getElementById("admin-aprovados");
  if (!caixa) return;
  if (!lista.length) {
    caixa.innerHTML = '<p class="muted-sm">Nenhum perfil aprovado ainda.</p>';
    return;
  }
  caixa.innerHTML = lista.map((p) => {
    FOTOS_MODERACAO[p.id] = p.fotoUrl || "";
    return `
    <div class="surface-card" style="margin-bottom:10px;padding:12px">
      <div class="card-top-row">
        <div style="min-width:0">
          <strong>${escaparHtml(p.nome || "Sem nome")}</strong> · <span class="muted-sm">${escaparHtml(p.codigoAnonimo || "")}</span>
          <br><span class="muted-sm">${escaparHtml(p.email || "sem e-mail")}${p.municipio ? " · " + escaparHtml(p.municipio) : ""}</span>
        </div>
        ${seloModeracao(p.statusModeracao)}
      </div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:10px">
        <button class="btn-outline-sm" onclick="verPerfilModeracao(${p.id})">Ver dados completos</button>
        ${p.fotoUrl ? `<button class="btn-outline-sm" onclick="verFotoModal('${escaparHtml(p.nome || "")}', ${p.id})">Ver foto</button>` : ""}
        <button class="btn-outline-sm" onclick="moderarPerfil(${p.id}, 'BLOQUEADO', 'Revisão do administrador')">Bloquear</button>
      </div>
    </div>`;
  }).join("");
}

async function verPerfilModeracao(talentoId) {
  try {
    const resp = await apiFetch(`/api/moderacao/perfis/${talentoId}`);
    if (!resp.ok) throw new Error("Não foi possível abrir o perfil.");
    const p = await resp.json();
    window.__fotoModeracao = p.fotoUrl || "";
    const cur = p.curriculo || {};
    const linha = (rotulo, valor) =>
      `<div style="display:flex;gap:8px;padding:3px 0"><span class="muted-sm" style="min-width:150px">${rotulo}</span><span>${escaparHtml(valor || "—")}</span></div>`;
    const comps = (p.competencias || []).map((c) => `${escaparHtml(c.nome || "")} (${c.proficiencia || 0}%)`).join(" · ");
    abrirModal(`
      <div class="card-top-row" style="margin-bottom:10px">
        <h3 style="margin:0">${escaparHtml(p.nome || "Sem nome")} · ${escaparHtml(p.codigoAnonimo || "")}</h3>
        ${seloModeracao(p.statusModeracao)}
      </div>
      ${p.fotoUrl ? `<img src="${escaparHtml(p.fotoUrl)}" alt="Foto do perfil" style="width:100%;max-width:260px;border-radius:12px;border:1px solid #334155;margin-bottom:10px" />` : '<p class="muted-sm">Sem foto no perfil.</p>'}
      ${linha("E-mail", p.email)}
      ${linha("Telefone", p.telefone)}
      ${linha("Nascimento", p.dataNascimento)}
      ${linha("Gênero", p.genero)}
      ${linha("Endereço", [p.logradouro, p.numero, p.complemento, p.bairro].filter(Boolean).join(", "))}
      ${linha("Cidade / UF", [p.municipio, p.estado].filter(Boolean).join(" / "))}
      ${linha("CEP", p.cep)}
      ${linha("Disponibilidade", p.disponibilidade)}
      ${linha("Área de interesse", p.areaProfissional)}
      ${linha("XP", String(p.xp || 0))}
      ${linha("Currículo preenchido", (p.percentualCurriculo || 0) + "%")}
      ${linha("Competências", comps)}
      <hr style="border-color:#334155;margin:12px 0" />
      ${linha("Título profissional", cur.tituloProfissional)}
      <div style="margin-top:8px"><span class="muted-sm">Resumo</span><p style="margin:4px 0 0;white-space:pre-wrap">${escaparHtml(cur.resumo || "—")}</p></div>
      <div style="margin-top:8px"><span class="muted-sm">Experiências</span><p style="margin:4px 0 0;white-space:pre-wrap">${escaparHtml(cur.experiencias || "—")}</p></div>
      <div style="margin-top:8px"><span class="muted-sm">Formação</span><p style="margin:4px 0 0;white-space:pre-wrap">${escaparHtml(cur.formacao || "—")}</p></div>
    `);
  } catch (e) {
    mostrarToast(e.message);
  }
}

async function moderarPerfil(talentoId, status, motivo) {
  try {
    const resp = await apiFetch(`/api/moderacao/perfis/${talentoId}`, {
      method: "PATCH",
      body: JSON.stringify({ status, motivo: motivo || "" })
    });
    if (!resp.ok) {
      const d = await resp.json().catch(() => ({}));
      throw new Error(d.erro || "Não foi possível registrar a decisão.");
    }
    mostrarToast(status === "APROVADO" ? "Perfil aprovado." : "Perfil bloqueado.");
    carregarModeracaoAdmin();
  } catch (e) {
    mostrarToast(e.message);
  }
}

function bloquearPerfil(talentoId) {
  const motivo = window.prompt("Motivo do bloqueio (o talento vê este texto):", "Foto ou texto inadequado");
  if (motivo === null) return;
  moderarPerfil(talentoId, "BLOQUEADO", motivo);
}

function lerCurriculo() {
  return (PERFIL_PROPRIO && PERFIL_PROPRIO.curriculo) || {};
}

function percentualCurriculo(cur) {
  const campos = [cur.tituloProfissional, cur.resumo, cur.experiencias, cur.formacao];
  const preenchidos = campos.filter((c) => (c || "").trim().length > 0).length;
  return Math.round((preenchidos / campos.length) * 100);
}

function abrirCurriculo() {
  if (!sessaoAtual || sessaoAtual.role !== "talento") {
    mostrarToast("Entre como talento para editar o seu perfil.");
    return;
  }
  const p = PERFIL_PROPRIO || {};
  const cur = lerCurriculo();
  const set = (id, valor) => {
    const el = document.getElementById(id);
    if (el) el.value = valor || "";
  };
  set("cur-nome", p.nome || sessaoAtual.nome);
  set("cur-email", p.email || sessaoAtual.usuario);
  set("cur-nascimento", p.dataNascimento);
  const campoNasc = document.getElementById("cur-nascimento");
  if (campoNasc) campoNasc.max = limiteNascimento16();
  set("cur-genero", p.genero);
  set("cur-telefone", p.telefone);
  set("cur-cep", p.cep);
  set("cur-logradouro", p.logradouro);
  set("cur-numero", p.numero);
  set("cur-complemento", p.complemento);
  set("cur-bairro", p.bairro);
  set("cur-cidade", p.municipio || sessaoAtual.municipio);
  set("cur-estado", p.estado);
  set("cur-disponibilidade", p.disponibilidade);
  set("cur-area", p.areaProfissional);
  fotoPerfilEscolhida = null;
  const preview = document.getElementById("cur-foto-preview");
  if (preview) {
    if (p.fotoUrl) {
      preview.src = p.fotoUrl;
      preview.classList.remove("hidden");
    } else {
      preview.removeAttribute("src");
      preview.classList.add("hidden");
    }
  }
  const btnRemover = document.getElementById("cur-foto-remover");
  if (btnRemover) btnRemover.classList.toggle("hidden", !p.fotoUrl);
  set("cur-titulo", cur.tituloProfissional);
  set("cur-resumo", cur.resumo);
  set("cur-exp", cur.experiencias);
  set("cur-formacao", cur.formacao);

  const status = document.getElementById("cur-status-moderacao");
  if (status) {
    if (p.statusModeracao === "BLOQUEADO") {
      status.textContent = "Perfil bloqueado pela moderação: " + (p.motivoModeracao || "conteúdo inadequado") + ". Corrija e salve para reenviar.";
      status.style.color = "#f87171";
    } else if (p.statusModeracao === "APROVADO") {
      status.textContent = "Perfil aprovado na conferência do administrador.";
      status.style.color = "#86efac";
    } else {
      status.textContent = "Perfil aguardando conferência do administrador.";
      status.style.color = "";
    }
  }

  const modal = document.getElementById("curriculo-modal");
  if (modal) modal.classList.remove("hidden");
}

function fecharModalCurriculo() {
  const modal = document.getElementById("curriculo-modal");
  if (modal) modal.classList.add("hidden");
}

async function buscarCep(valor) {
  const cep = (valor || "").replace(/\D/g, "");
  if (cep.length !== 8) return;
  try {
    const r = await fetch("https://viacep.com.br/ws/" + cep + "/json/");
    const d = await r.json();
    if (d.erro) {
      mostrarToast("CEP não encontrado.");
      return;
    }
    const preencher = (id, v) => {
      const el = document.getElementById(id);
      if (el && !el.value) el.value = v || "";
    };
    preencher("cur-logradouro", d.logradouro);
    preencher("cur-bairro", d.bairro);
    preencher("cur-cidade", d.localidade);
    preencher("cur-estado", d.uf);
    mostrarToast("Endereço preenchido pelo CEP. Confira o número.");
  } catch (_) {
    mostrarToast("Não foi possível consultar o CEP agora. Preencha o endereço à mão.");
  }
}

function escolherFotoPerfil(input) {
  const campo = input || document.getElementById("cur-foto-arquivo");
  const aviso = document.getElementById("cur-foto-aviso");
  if (aviso) { aviso.textContent = ""; aviso.classList.add("hidden"); }
  const arquivo = campo && campo.files && campo.files[0];
  if (!arquivo) {
    mostrarToast("Nenhum arquivo escolhido. Clique em Escolher arquivo e selecione uma imagem de até 2 MB.");
    if (aviso) {
      aviso.textContent = "Nenhuma imagem foi escolhida. Se o arquivo tem mais de 2 MB, reduza e tente de novo.";
      aviso.classList.remove("hidden");
    }
    return;
  }
  const nome = (arquivo.name || "").toLowerCase();
  const tipoOk = /^image\/(png|jpe?g|webp)$/.test(arquivo.type || "") || /\.(png|jpe?g|webp)$/.test(nome);
  if (!tipoOk) {
    mostrarToast("Formato não aceito: " + (arquivo.name || "arquivo") + ". Use JPG, PNG ou WEBP.");
    if (aviso) { aviso.textContent = "Formato não aceito. Use JPG, PNG ou WEBP."; aviso.classList.remove("hidden"); }
    if (campo) campo.value = "";
    return;
  }
  if (arquivo.size > 2 * 1024 * 1024) {
    const mb = (arquivo.size / (1024 * 1024)).toFixed(1).replace(".", ",");
    mostrarToast("A imagem tem " + mb + " MB e não foi enviada: o limite é 2 MB. Escolha uma imagem menor.");
    const aviso = document.getElementById("cur-foto-aviso");
    if (aviso) {
      aviso.textContent = "Não foi possível usar esta imagem: " + mb + " MB (limite 2 MB).";
      aviso.classList.remove("hidden");
    }
    if (campo) campo.value = "";
    return;
  }
  const leitor = new FileReader();
  leitor.onerror = () => mostrarToast("Não foi possível ler o arquivo. Tente outra imagem.");
  leitor.onload = () => {
    const img = new Image();
    img.onerror = () => mostrarToast("Este arquivo não é uma imagem válida.");
    img.onload = () => {
      const lado = Math.min(1, 512 / Math.max(img.width, img.height));
      const canvas = document.createElement("canvas");
      canvas.width = Math.max(1, Math.round(img.width * lado));
      canvas.height = Math.max(1, Math.round(img.height * lado));
      canvas.getContext("2d").drawImage(img, 0, 0, canvas.width, canvas.height);
      fotoPerfilEscolhida = canvas.toDataURL("image/jpeg", 0.85);
      const preview = document.getElementById("cur-foto-preview");
      if (preview) {
        preview.src = fotoPerfilEscolhida;
        preview.classList.remove("hidden");
      }
      const btnRemover = document.getElementById("cur-foto-remover");
      if (btnRemover) btnRemover.classList.remove("hidden");
      mostrarToast("Foto pronta (" + canvas.width + "x" + canvas.height + "). Salve para guardar no perfil.");
    };
    img.src = leitor.result;
  };
  leitor.readAsDataURL(arquivo);
}

function removerFotoPerfil() {
  fotoPerfilEscolhida = "";
  const input = document.getElementById("cur-foto-arquivo");
  if (input) input.value = "";
  const preview = document.getElementById("cur-foto-preview");
  if (preview) {
    preview.removeAttribute("src");
    preview.classList.add("hidden");
  }
  const btnRemover = document.getElementById("cur-foto-remover");
  if (btnRemover) btnRemover.classList.add("hidden");
  mostrarToast("Foto marcada para remoção. Clique em salvar.");
}

function limiteNascimento16() {
  const hoje = new Date();
  const limite = new Date(hoje.getFullYear() - 16, hoje.getMonth(), hoje.getDate());
  const iso = limite.toISOString().slice(0, 10);
  return iso;
}

function idadeEmAnos(dataIso) {
  if (!dataIso) return null;
  const d = new Date(dataIso + "T00:00:00");
  if (isNaN(d.getTime())) return null;
  const hoje = new Date();
  let idade = hoje.getFullYear() - d.getFullYear();
  const aindaNaoFeZ = hoje.getMonth() < d.getMonth()
    || (hoje.getMonth() === d.getMonth() && hoje.getDate() < d.getDate());
  if (aindaNaoFeZ) idade--;
  return idade;
}

async function salvarCurriculo(event) {
  event.preventDefault();
  const val = (id) => (document.getElementById(id)?.value || "").trim();
  const nascimento = val("cur-nascimento");
  if (nascimento) {
    const idade = idadeEmAnos(nascimento);
    if (idade === null || idade < 16) {
      mostrarToast("É preciso ter 16 anos ou mais: confira a data de nascimento (quem completa 16 anos hoje já pode).");
      const campo = document.getElementById("cur-nascimento");
      if (campo) { campo.value = ""; campo.focus(); }
      return;
    }
  }
  const corpo = {
    nome: val("cur-nome"),
    email: val("cur-email"),
    dataNascimento: val("cur-nascimento"),
    genero: val("cur-genero"),
    telefone: val("cur-telefone"),
    cep: val("cur-cep"),
    logradouro: val("cur-logradouro"),
    numero: val("cur-numero"),
    complemento: val("cur-complemento"),
    bairro: val("cur-bairro"),
    municipio: val("cur-cidade"),
    estado: val("cur-estado").toUpperCase(),
    disponibilidade: val("cur-disponibilidade"),
    areaProfissional: val("cur-area"),
    fotoUrl: fotoPerfilEscolhida === null ? (PERFIL_PROPRIO.fotoUrl || "") : fotoPerfilEscolhida,
    tituloProfissional: val("cur-titulo"),
    resumo: val("cur-resumo"),
    experiencias: val("cur-exp"),
    formacao: val("cur-formacao")
  };
  try {
    const r = await apiFetch("/api/lgpd/perfil", { method: "PATCH", body: JSON.stringify(corpo) });
    Object.assign(PERFIL_PROPRIO, r || {}, {
      curriculo: (r && r.curriculo) || {
        tituloProfissional: corpo.tituloProfissional,
        resumo: corpo.resumo,
        experiencias: corpo.experiencias,
        formacao: corpo.formacao
      }
    });
    if (sessaoAtual) {
      sessaoAtual.nome = corpo.nome || sessaoAtual.nome;
      sessaoAtual.municipio = corpo.municipio || sessaoAtual.municipio;
      try {
        sessionStorage.setItem("vhs_sessao", JSON.stringify(sessaoAtual));
      } catch (_) {}
    }
    PERFIL_PROPRIO.telefone = corpo.telefone;
    PERFIL_PROPRIO.cep = corpo.cep;
    PERFIL_PROPRIO.logradouro = corpo.logradouro;
    PERFIL_PROPRIO.numero = corpo.numero;
    PERFIL_PROPRIO.complemento = corpo.complemento;
    PERFIL_PROPRIO.bairro = corpo.bairro;
    PERFIL_PROPRIO.estado = corpo.estado;
    PERFIL_PROPRIO.dataNascimento = corpo.dataNascimento;
    PERFIL_PROPRIO.genero = corpo.genero;
    PERFIL_PROPRIO.disponibilidade = corpo.disponibilidade;
    PERFIL_PROPRIO.areaProfissional = corpo.areaProfissional;
    PERFIL_PROPRIO.email = corpo.email || PERFIL_PROPRIO.email;
    try { sessionStorage.setItem("vhs_perfil", JSON.stringify(PERFIL_PROPRIO)); } catch (_) {}
    fecharModalCurriculo();
    aplicarFotoNoAvatar();
    abrirMeusDados();
    aplicarEstadoSessaoNaUI();
    atualizarPainelNovoTalento();
    mostrarToast("Perfil salvo na sua conta.");
  } catch (e) {
    mostrarToast(e.message || "Não foi possível salvar o perfil agora.");
  }
}

function atualizarPainelNovoTalento() {
  const caixa = document.getElementById("boas-vindas-novo");
  if (!caixa) return;
  const logado = sessaoAtual && sessaoAtual.role === "talento";
  caixa.classList.toggle("hidden", !logado);
  if (!logado) return;

  const cur = lerCurriculo();
  const pct = percentualCurriculo(cur);
  const elXp = document.getElementById("passo-xp");
  if (elXp) elXp.textContent = (PERFIL_PROPRIO.xp || 0) + " XP";
  const elCur = document.getElementById("passo-curriculo");
  if (elCur) elCur.textContent = pct + "%";

  const entregues = PERFIL_PROPRIO.desafiosEntregues || 0;
  const aprovados = PERFIL_PROPRIO.desafiosAprovados || 0;
  const comps = (PERFIL_PROPRIO.competencias || []).length;
  const xpAtual = PERFIL_PROPRIO.xp || 0;
  const titulo = document.getElementById("passo-titulo");
  if (titulo) titulo.textContent = (xpAtual > 0 || aprovados > 0)
    ? "Seu perfil está evoluindo."
    : "Sua conta está criada. Agora é construir o perfil.";
  const sub = document.getElementById("passo-subtitulo");
  if (sub) sub.textContent = (xpAtual > 0 || aprovados > 0)
    ? `${xpAtual} XP conquistados · ${comps} competência${comps === 1 ? "" : "s"} validada${comps === 1 ? "" : "s"} · ${aprovados} entrega${aprovados === 1 ? "" : "s"} aprovada${aprovados === 1 ? "" : "s"}. Continue nas trilhas para subir no ranking.`
    : "Seu XP e suas competências começam em zero: o que conta aqui é trilha concluída e entrega aprovada.";
  const elDes = document.getElementById("passo-desafios");
  if (elDes) elDes.textContent = entregues + (entregues === 1 ? " entregue" : " entregues") + " · " + aprovados + " aprovado" + (aprovados === 1 ? "" : "s");

  const elTri = document.getElementById("passo-trilhas");
  if (elTri) {
    const feitas = (perfilDoTalentoLogado() || {}).trilhasConcluidas || [];
    elTri.textContent = feitas.length + " de " + (DATA.trilhas ? DATA.trilhas.length : 14);
  }

  const resumo = document.getElementById("curriculo-resumo");
  if (resumo) {
    resumo.innerHTML = pct > 0
      ? `<div class="drawer-box" style="padding:12px"><strong>${escaparHtml(cur.tituloProfissional || "Currículo em andamento")}</strong><br><span class="muted-sm">${escaparHtml((cur.resumo || "").slice(0, 180))}</span></div>`
      : '<p class="muted-sm" style="margin:0">Seu currículo ainda está vazio: comece pelo título profissional e um resumo curto.</p>';
  }
}

function rotuloFinalidade(f) {
  return f === "MARKETING" ? "Comunicações e novidades por e-mail" : "Termos de Uso e Política de Privacidade";
}

function fecharModalLgpd() {
  const modal = document.getElementById("lgpd-modal");
  if (modal) modal.classList.add("hidden");
}

async function abrirMeusDados() {
  if (!sessaoAtual) {
    mostrarToast("Entre na sua conta para ver os seus dados.");
    return;
  }
  const modal = document.getElementById("lgpd-modal");
  const corpo = document.getElementById("lgpd-corpo");
  if (!modal || !corpo) return;
  modal.classList.remove("hidden");
  corpo.innerHTML = '<p class="muted-sm">Carregando os seus dados…</p>';
  try {
    const respDados = await apiFetch("/api/lgpd/meus-dados");
    if (!respDados || !respDados.ok) throw new Error("api");
    const d = await respDados.json();
    const consentimentoMarketing = (d.consentimentos || []).find((c) => c.finalidade === "MARKETING");
    const marketingAceito = !!(consentimentoMarketing && consentimentoMarketing.aceito);
    const cons = (d.consentimentos || [])
      .map((c) => {
        const ehMarketing = c.finalidade === "MARKETING";
        return `
        <div class="drawer-box" style="padding:10px;margin-bottom:8px">
          <div class="card-top-row">
            <div>
              <strong>${rotuloFinalidade(c.finalidade)}</strong><br>
              <span class="muted-sm">${ehMarketing
                ? (c.aceito ? "Você aceitou receber novidades" : "Você recusou as novidades")
                : "Você aceitou os Termos e a Política de Privacidade"} ·
                versão ${c.versao} · ${new Date(c.dataAceite || c.dataRevogacao || Date.now()).toLocaleDateString("pt-BR")}${c.dataRevogacao ? " · revogado em " + new Date(c.dataRevogacao).toLocaleDateString("pt-BR") : ""}</span>
            </div>
            ${ehMarketing
              ? (c.aceito
                  ? `<button class="btn-outline-sm" onclick="decidirMarketing(false)">Recusar novidades</button>`
                  : `<button class="btn-outline-sm" onclick="decidirMarketing(true)">Aceitar novidades</button>`)
              : `<span class="pill-green-soft">aceite obrigatório</span>`}
          </div>
        </div>`;
      })
      .join("");
    const ehAdmin = String(d.papel || "").toUpperCase() === "ADMIN";
    corpo.innerHTML = `
      <div class="drawer-box" style="padding:12px;margin-bottom:12px">
        <strong>${escaparHtml(d.nome || d.email)}</strong><br>
        <span class="muted-sm">${escaparHtml(d.email)} · perfil ${escaparHtml(d.papel)}${d.codigoAnonimo ? " · " + escaparHtml(d.codigoAnonimo) : ""}</span><br>
        <span class="muted-sm">XP: ${d.xp ?? 0} · competências: ${(d.competencias || []).length ? escaparHtml(d.competencias.join(", ")) : "nenhuma ainda"} · trilhas concluídas: ${(d.trilhasConcluidas || []).length}</span>
      </div>
      <h4 style="margin:4px 0 8px">Dados do meu perfil</h4>
      ${(() => {
        const local = perfilLocalDoTalento();
        const p = Object.assign({}, local, d.perfil || {});
        Object.keys(p).forEach((k) => { if (!p[k]) delete p[k]; });
        const doServidor = d.perfil || {};
        const linha = linhaDado;
        const cur = Object.assign({}, (local.curriculo || {}), d.curriculo || {});
        Object.keys(cur).forEach((k) => { if (!cur[k]) delete cur[k]; });
        return `
        <div class="drawer-box" style="padding:12px;margin-bottom:12px">
          ${linha("Nome", p.nome || d.nome)}
          ${linha("E-mail", p.email || d.email)}
          ${linha("Telefone", p.telefone)}
          ${linha("Nascimento", p.dataNascimento)}
          ${linha("Gênero", p.genero)}
          ${linha("Endereço", [p.logradouro, p.numero, p.complemento, p.bairro].filter(Boolean).join(", "))}
          ${linha("Cidade / UF", [p.municipio, p.estado].filter(Boolean).join(" / "))}
          ${linha("CEP", p.cep)}
          ${linha("Disponibilidade", p.disponibilidade)}
          ${linha("Área de interesse", p.areaProfissional)}
          ${linha("Conferência do perfil", p.statusModeracao === "APROVADO" ? "aprovado" : p.statusModeracao === "BLOQUEADO" ? "bloqueado — " + (p.motivoModeracao || "") : "aguardando o administrador")}
          ${linha("Título profissional", cur.tituloProfissional)}
          ${linha("Resumo", cur.resumo)}
          ${linha("Experiências", cur.experiencias)}
          ${linha("Formação", cur.formacao)}
          <button class="btn-outline-sm" style="margin-top:10px" onclick="fecharModalLgpd(); abrirCurriculo()">Corrigir meus dados</button>
        </div>`;
      })()}
      ${ehAdmin ? "" : `
        <h4 style="margin:12px 0 8px">Segurança da conta</h4>
        <div class="drawer-box" style="padding:12px;margin-bottom:12px">
          <div class="card-top-row">
            <div>
              <strong>Senha de acesso</strong><br>
              <span class="muted-sm">Alterar a senha mantém sua conta protegida.</span>
            </div>
            <button class="btn-outline-sm" onclick="fecharModalLgpd(); abrirModalTrocarSenha()">Alterar senha</button>
          </div>
        </div>
      `}
      <h4 style="margin:4px 0 8px">Consentimentos</h4>
      ${cons || '<div class="drawer-box" style="padding:10px;margin-bottom:8px"><span class="muted-sm">Você aceitou os Termos de Uso e a Política de Privacidade ao criar a conta.</span></div>'}
      ${consentimentoMarketing ? "" : `<div class="drawer-box" style="padding:10px;margin-bottom:8px">
        <div class="card-top-row">
          <div>
            <strong>Quer receber novidades por e-mail?</strong><br>
            <span class="muted-sm">Escolha: aceitar ou recusar. A escolha fica registrada e pode ser mudada depois.</span>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap">
            <button class="btn-outline-sm" onclick="decidirMarketing(true)">Aceitar</button>
            <button class="btn-outline-sm" onclick="decidirMarketing(false)">Recusar</button>
          </div>
        </div>
      </div>`}
      ${ehAdmin ? "" : `
        <h4 style="margin:16px 0 8px">Seus direitos</h4>
        <p class="muted-sm" style="margin:0 0 10px">
          Você pode acessar, corrigir (pelo currículo) e eliminar os seus dados a qualquer momento.
          O aceite dos Termos de Uso e da Política de Privacidade é condição para ter conta: ele não é
          revogável — se não quiser mais, exclua a conta (o registro do aceite fica como prova legal).
          O ranking é feito sem nome, foto, gênero ou CEP: o nome só aparece ao recrutador quando a entrevista é marcada.
        </p>
        <button class="btn-outline-sm" style="border-color:#b91c1c;color:#b91c1c" onclick="abrirExclusaoConta()">Excluir minha conta e meus dados</button>
      `}
      <p class="muted-sm" style="margin-top:10px">Encarregado de dados (DPO): dpo@verdehubskills.com.br</p>
    `;
  } catch (e) {
    const local = perfilLocalDoTalento();
    corpo.innerHTML = `
      <p class="muted-sm" style="margin:0 0 10px">Não foi possível falar com o servidor agora: abaixo estão os
      dados guardados nesta sessão. <button class="btn-outline-sm" onclick="abrirMeusDados()">Tentar de novo</button></p>
      <div class="drawer-box" style="padding:12px">
        ${linhaDado("Nome", local.nome)}
        ${linhaDado("E-mail", local.email)}
        ${linhaDado("Telefone", local.telefone)}
        ${linhaDado("Cidade / UF", [local.municipio, local.estado].filter(Boolean).join(" / "))}
        ${linhaDado("Título profissional", local.curriculo && local.curriculo.tituloProfissional)}
        ${linhaDado("Resumo", local.curriculo && local.curriculo.resumo)}
      </div>`;
  }
}

function perfilLocalDoTalento() {
  try {
    const bruto = sessionStorage.getItem("vhs_perfil") || localStorage.getItem("vhs_perfil");
    return bruto ? JSON.parse(bruto) : {};
  } catch (_) {
    return {};
  }
}

function linhaDado(rotulo, valor) {
  return `<div class="profile-data-row"><span class="muted-sm">${rotulo}</span><span class="profile-data-value">${escaparHtml(valor || "—")}</span></div>`;
}

function fecharMeusDados() {
  const modal = document.getElementById("lgpd-modal");
  if (modal) modal.classList.add("hidden");
}

async function decidirMarketing(aceito) {
  try {
    const resp = await apiFetch("/api/lgpd/consentimentos/marketing", {
      method: "POST",
      body: JSON.stringify({ aceito })
    });
    if (!resp.ok) throw new Error("Não foi possível registrar sua escolha.");
    mostrarToast(aceito ? "Você vai receber as novidades." : "Escolha registrada: sem novidades por e-mail.");
    abrirMeusDados();
  } catch (e) {
    mostrarToast(e.message);
  }
}

async function revogarConsentimento(finalidade) {
  if (String(finalidade).toUpperCase() !== "MARKETING") {
    mostrarToast("Os Termos e a Política de Privacidade são condição para ter conta: para encerrar, exclua a conta em Meus dados.");
    return;
  }
  try {
    await apiFetch(`/api/lgpd/consentimentos/${finalidade}/revogar`, { method: "POST" });
    mostrarToast("Consentimento revogado.");
    abrirMeusDados();
  } catch (e) {
    mostrarToast(e.message || "Não foi possível revogar agora.");
  }
}

function abrirExclusaoConta() {
  const caixa = document.getElementById("lgpd-exclusao");
  const codigo = document.getElementById("lgpd-codigo");
  const info = document.getElementById("lgpd-codigo-info");
  if (codigo) codigo.value = "";
  if (info) {
    info.textContent = "";
    info.classList.add("hidden");
  }
  mostrarCodigoDemo("lgpd-codigo-demo", null);
  if (caixa) caixa.classList.remove("hidden");
}

async function solicitarCodigoExclusaoConta() {
  const info = document.getElementById("lgpd-codigo-info");
  try {
    const resp = await apiFetch("/api/auth/excluir-conta/codigo", { method: "POST" });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(dados.message || dados.erro || "Não foi possível enviar o código.");
    if (info) {
      info.textContent = dados.mensagem || "Se o e-mail puder receber o código, enviaremos uma mensagem válida por 10 minutos.";
      info.classList.remove("hidden");
    }
    const codigo = document.getElementById("lgpd-codigo");
    if (codigo) codigo.value = "";
    mostrarCodigoDemo("lgpd-codigo-demo", dados);
  } catch (e) {
    if (info) {
      info.textContent = e.message === "401" ? "Sua sessão expirou. Entre novamente." : (e.message || "Não foi possível enviar o código.");
      info.classList.remove("hidden");
    }
  }
}

async function confirmarExclusaoConta(event) {
  event.preventDefault();
  const senha = (document.getElementById("lgpd-senha")?.value || "").trim();
  const codigo = (document.getElementById("lgpd-codigo")?.value || "").trim();
  if (!senha) return mostrarToast("Digite sua senha para confirmar.");
  if (!/^\d{6}$/.test(codigo)) return mostrarToast("Informe o código de 6 dígitos enviado por e-mail.");
  try {
    const resp = await apiFetch("/api/lgpd/conta", { method: "DELETE", body: JSON.stringify({ senha, codigo }) });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(dados.message || dados.erro || "Não foi possível excluir a conta.");
    fecharMeusDados();
    fazerLogout();
    mostrarToast(dados.mensagem || "Conta excluída: seus dados pessoais foram anonimizados.");
  } catch (e) {
    mostrarToast(e.message || "Não foi possível excluir a conta.");
  }
}

function navegar(secaoId) {
  document.getElementById("nav-principal")?.classList.remove("nav-mobile-aberta");
  const botaoMenu = document.getElementById("btn-menu-mobile");
  botaoMenu?.setAttribute("aria-expanded", "false");
  botaoMenu?.setAttribute("aria-label", "Abrir menu");
  fecharDesafioModal();

  if (ROTAS_TALENTO.includes(secaoId)) {
    if (!sessaoAtual) {
      abrirModalLogin("talento");
      mostrarToast("Faça login como Talento (talento / talento) para acessar este painel.");
      return;
    }
    if (sessaoAtual.role !== "talento") {
      mostrarToast("Acesso negado: você está logado como Recrutador. Saia da sessão para entrar como Talento.");
      return;
    }
  }

  if (ROTAS_RECRUTADOR.includes(secaoId)) {
    if (!sessaoAtual) {
      abrirModalLogin("recrutador");
      mostrarToast("Faça login como Recrutador (recrutador / recrutador) para acessar este portal.");
      return;
    }
    if (sessaoAtual.role !== "recrutador") {
      mostrarToast("Acesso negado: esta área é do recrutador. Saia da sessão para entrar com um login de recrutador.");
      return;
    }
  }

  if (ROTAS_ADMIN.includes(secaoId)) {
    if (!sessaoAtual) {
      abrirModalLogin("admin");
      mostrarToast("Entre com a conta de administrador para gerenciar acessos.");
      return;
    }
    if (sessaoAtual.role !== "admin") {
      mostrarToast("Acesso negado: só o administrador da plataforma gerencia acessos.");
      return;
    }
    if (secaoId === "admin-gestao") {
      carregarCandidaturasRecebidasAdmin();
      carregarVagasAdmin();
      carregarUsuariosAdmin();
      carregarModeracaoAdmin();
    }
  }

  document.querySelectorAll(".view-section").forEach((sec) => sec.classList.add("hidden"));
  const alvo = document.getElementById(secaoId);
  if (alvo) alvo.classList.remove("hidden");

  const navAtivo = secaoId === "admin-gestao" ? "admin" : secaoId;
  document.querySelectorAll(".mainnav button").forEach((btn) => {
    btn.classList.toggle("ativo", btn.dataset.nav === navAtivo);
  });

  window.scrollTo({ top: 0, behavior: "smooth" });
}

function trocarTalentoDemo(codigo) {
  if (sessaoAtual && sessaoAtual.role === "talento") {
    mostrarToast("Você está logado: seu painel mostra apenas o seu perfil.");
    return;
  }
  talentoAtivoCodigo = codigo;
  const ativo = obterTalentoAtivo();
  document.getElementById("header-nome").textContent = ativo.codigo;
  document.getElementById("header-sub").textContent = `Talento · ${ativo.municipio}, ${ativo.estado || "RS"}`;
  renderTudo();
  carregarSessaoSalva();
}

function blocoCandidaturasHTML() {
  const triagem = entrevistas.filter((e) => e.status === "Em Triagem às Cegas");
  if (!triagem.length) return "";
  const ranking = obterRankingOrdenado();
  return (
    `<article class="desafio-card" style="margin-bottom:12px"><strong>Candidaturas em triagem às cegas (${triagem.length})</strong>` +
    triagem
      .map((e) => {
        const talento = DATA.talentos.find((x) => x.codigo === e.codigo);
        const posicao = ranking.findIndex((x) => x.codigo === e.codigo) + 1;
        const vaga = DATA.vagas.find((v) => v.id === e.vagaId);
        const match = talento ? calcularMatch(talento) : 0;
        const aderencia = talento && vaga ? aderenciaVaga(talento, vaga) : 0;
        return `<div style="margin-top:10px;padding-top:10px;border-top:1px solid var(--border)">
          <p class="muted-sm"><strong>#${posicao} no ranking</strong> · ${e.codigo} · ${e.vaga || "Vaga " + e.vagaId}</p>
          <p class="muted-sm">Skill Match ${fmtPct(match)}% · Aderência à vaga ${fmtPct(aderencia)}% · ${talento?.xp || 0} XP · ${(talento?.trilhasIds || []).length} trilhas concluídas · identidade preservada</p>
          <button class="btn-primary-sm" onclick="solicitarEntrevistaCandidatura('${e.codigo}', ${e.vagaId})">Solicitar entrevista e desbloquear nome</button>
        </div>`;
      })
      .join("") +
    `</article>`
  );
}

async function solicitarEntrevistaCandidatura(codigo, vagaId, talentoIdInformado) {
  const vaga = DATA.vagas.find((v) => Number(v.id) === Number(vagaId)) || {};
  const talento = DATA.talentos.find((x) => x.codigo === codigo) || { codigo };
  const talentoId = Number(talentoIdInformado || talento.id) || 0;
  let nomeReal = modoDemonstracao ? talento.nome || "" : "";
  if (apiOnline) {
    try {
      if (!modoDemonstracao && !talentoId) {
        throw new Error("Não foi possível identificar o talento desta candidatura.");
      }
      const resp = await apiFetch(modoDemonstracao
        ? "/api/recrutamento/solicitar-entrevista"
        : "/api/candidaturas/entrevista", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(modoDemonstracao
          ? { vagaId: Number(vagaId), talentoCodigo: codigo, talentoId }
          : { vagaId: Number(vagaId), talentoId })
      });
      const json = await resp.json().catch(() => ({}));
      if (!resp.ok) {
        throw new Error(json.erro || json.message || "Não foi possível solicitar a entrevista.");
      }
      CONTATOS_REAIS[codigo] = { email: json.email || "", telefone: "" };
      if (json.nomeCompleto) nomeReal = json.nomeCompleto;
    } catch (error) {
      mostrarToast(error.message || "Não foi possível solicitar a entrevista.");
      return;
    }
  }
  const jaExiste = entrevistas.find((e) => e.codigo === codigo && Number(e.vagaId) === Number(vagaId));
  if (!jaExiste) {
    entrevistas.unshift({
      codigo, vagaId: Number(vagaId), talentoId,
      nomeDesbloqueado: nomeReal || codigo,
      vaga: vaga.titulo || `Vaga ${vagaId}`,
      status: "Aguardando agendamento",
      observacao: "Entrevista solicitada a partir da candidatura."
    });
  } else {
    jaExiste.status = "Aguardando agendamento";
  }
  salvarEstado();
  renderKanban();
  const statEnt = document.getElementById("stat-entrevistas");
  if (statEnt) statEnt.textContent = String(entrevistas.length);
  const funilEnt = document.getElementById("funil-ent");
  if (funilEnt) funilEnt.textContent = String(entrevistas.length);
  atualizarFunilRecrutador();
  trocarAbaRecrutador("entrevistas");
  mostrarToast(`Entrevista de ${codigo} solicitada. Escolha o horário na coluna "Aguardando agendamento".`);
  const card = [...document.querySelectorAll("#kanban .kanban-card")]
    .find((el) => el.innerText.includes(codigo));
  if (card) {
    card.scrollIntoView({ behavior: "smooth", block: "center" });
    card.classList.add("kanban-card-destaque");
    setTimeout(() => card.classList.remove("kanban-card-destaque"), 2500);
  }
}

let CANDIDATURAS_RECEBIDAS = [];
let FILA_ENTREGAS = [];

function sincronizarKanbanComCandidaturas(blocos) {
  if (!Array.isArray(blocos)) return;
  if (!modoDemonstracao) entrevistas = [];
  for (const bloco of blocos) {
    const vaga = bloco.vaga || {};
    for (const c of bloco.lista || []) {
      const status = String(c.status || "").toUpperCase();
      if (!["ENTREVISTA_SOLICITADA", "ENTREVISTA_MARCADA", "APROVADA", "RECUSADA"].includes(status)) {
        continue;
      }
      const existe = entrevistas.find((e) =>
        e.codigo === c.codigo && Number(e.vagaId) === Number(vaga.id)
      );
      const item = {
        codigo: c.codigo,
        talentoId: Number(c.talentoId || 0) || null,
        vagaId: Number(vaga.id),
        vaga: vaga.titulo || c.vaga || `Vaga ${vaga.id}`,
        nomeDesbloqueado: c.nomeDesbloqueado || c.nomeCompleto || existe?.nomeDesbloqueado || "",
        status: status === "ENTREVISTA_SOLICITADA"
          ? "Aguardando agendamento"
          : status === "ENTREVISTA_MARCADA"
            ? "Entrevista Confirmada"
            : "Concluída / Contratada",
        agendamento: c.entrevista
          ? new Date(c.entrevista).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" })
          : "",
        observacao: status === "ENTREVISTA_SOLICITADA"
          ? "Entrevista solicitada a partir da candidatura."
          : status === "ENTREVISTA_MARCADA"
            ? "Entrevista confirmada a partir da candidatura."
            : "Decisão registrada nesta candidatura.",
        decisao: status === "APROVADA" ? "Aprovado" : status === "RECUSADA" ? "Não aprovado" : ""
      };
      if (c.emailDesbloqueado) {
        CONTATOS_REAIS[c.codigo] = { email: c.emailDesbloqueado, telefone: "" };
      }
      if (existe) Object.assign(existe, item);
      else entrevistas.push(item);
    }
  }
  salvarEstado();
  renderKanban();
  atualizarFunilRecrutador();
}

function linhaCandidatoHTML(c, vaga, mostrarAcoes = true) {
  const tal = DATA.talentos.find((t) => Number(t.id) === Number(c.talentoId)) || { codigo: c.codigo, competencias: [] };
  const talentoId = c.talentoId ?? tal.id;
  const ader = typeof c.aderencia === "number" ? c.aderencia : aderenciaVaga(tal, vaga);
  const match = typeof c.match === "number" ? c.match : calcularMatch(tal);
  const comps = (c.competencias || tal.competencias || [])
    .slice(0, 4).map((x) => `${escaparHtml(x.nome)} <strong>${x.proficiencia || 0}</strong>`).join(" · ")
    || "sem competência validada ainda";
  const ia = c.ia || {};
  const status = c.status === "EM_ANALISE" ? "em triagem"
    : c.status === "ENTREVISTA_SOLICITADA" ? "entrevista solicitada"
    : c.status === "ENTREVISTA_MARCADA" ? "entrevista marcada"
    : c.status === "APROVADA" ? "aprovada"
    : c.status === "RECUSADA" ? "recusada" : escaparHtml(c.status || "");
  const decidida = c.status === "APROVADA" || c.status === "RECUSADA";
  const marcada = c.status === "ENTREVISTA_MARCADA";
  const fortes = (ia.fortes || []).map((x) => escaparHtml(x));
  const fracos = (ia.fracos || []).map((x) => escaparHtml(x));
  return `
    <div class="cand-linha">
      <div class="cand-info">
        <span class="cand-vaga">Vaga ${vaga.id} · ${escaparHtml(vaga.titulo || c.vaga || "Oportunidade")}</span>
        <strong class="cand-codigo">${escaparHtml(c.codigo)}</strong>
        <span class="muted-sm">${escaparHtml(c.municipio || tal.municipio || "")} · <strong>${c.xp ?? tal.xp ?? 0} XP</strong> · aderência <strong class="xp-green-text">${fmtPct(ader)}%</strong> · skill match ${fmtPct(match)}%</span>
        <small class="muted">Competências: ${comps}</small>
        ${ia.recomendacao ? `<div class="cand-ia">
          <strong>🤖 ${escaparHtml(ia.recomendacao)}</strong>
          <span class="muted-sm">${escaparHtml(ia.resumo || "")}</span>
          ${fortes.length ? `<span class="cand-forte">+ ${fortes.join(" · ")}</span>` : ""}
          ${fracos.length ? `<span class="cand-fraco">− ${fracos.join(" · ")}</span>` : ""}
        </div>` : ""}
      </div>
      <div class="cand-acoes">
        ${talentoId != null ? `<button class="btn-outline-sm" aria-label="Ver detalhes anônimos de ${escaparHtml(c.codigo)}" onclick="abrirDetalhesCandidato(${Number(vaga.id)}, ${Number(talentoId)})">Ver competências, trilhas e IA</button>` : ""}
        <span class="pill-outline">${status}</span>
        ${mostrarAcoes && !decidida ? `
          ${c.status === "ENTREVISTA_SOLICITADA" || c.status === "ENTREVISTA_MARCADA"
            ? `<span class="muted-sm">${marcada ? "entrevista marcada" : "entrevista solicitada"}</span>
               <button class="btn-primary-sm" onclick="decidirCandidato('${escaparHtml(c.codigo)}', ${vaga.id}, true, ${c.talentoId || 0})">Aprovar</button>`
          : `<button class="btn-primary-sm" onclick="solicitarEntrevistaCandidatura('${escaparHtml(c.codigo)}', ${vaga.id}, ${Number(talentoId) || 0})">Solicitar entrevista</button>`}
          <button class="btn-outline-sm" onclick="recusarCandidatura('${escaparHtml(c.codigo)}', ${vaga.id})">Recusar</button>` : ""}
      </div>
    </div>`;
}

async function recusarCandidatura(codigo, vagaId) {
  const vaga = DATA.vagas.find((v) => Number(v.id) === Number(vagaId)) || {};
  const ok = window.confirm(`Recusar a candidatura de ${codigo} para "${vaga.titulo || "esta vaga"}"?`);
  if (!ok) return;
  const cand = (CANDIDATURAS_RECEBIDAS || []).flatMap((b) => b.lista || []).find((c) => c.codigo === codigo);
  const talentoId = cand?.talentoId || (DATA.talentos.find((t) => t.codigo === codigo) || {}).id;
  if (apiOnline && talentoId) {
    try {
      const resp = await apiFetch("/api/candidaturas/decisao", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ vagaId: Number(vagaId), talentoId: Number(talentoId), decisao: "RECUSADA" })
      });
      if (!resp.ok) {
        const d = await resp.json().catch(() => ({}));
        mostrarToast(d.erro || "Não foi possível registrar a recusa.");
        return;
      }
    } catch (_) {
      mostrarToast("Sem conexão com o servidor: a recusa não foi registrada.");
      return;
    }
  }
  mostrarToast(`Candidatura de ${codigo} recusada nesta vaga.`);
  await carregarCandidaturasRecebidas();
  await carregarCandidaturasRecebidasAdmin();
  if (document.getElementById("rtab-triagem") && !document.getElementById("rtab-triagem").classList.contains("hidden")) renderRanking();
}


function deduplicarCandidaturas(lista, vagaFallback) {
  const vistos = new Set();
  return (Array.isArray(lista) ? lista : []).filter((candidatura) => {
    const vagaId = candidatura.vagaId ?? candidatura.vaga?.id ?? vagaFallback;
    const talentoId = candidatura.talentoId ?? candidatura.talento?.id;
    const chave = talentoId != null && vagaId != null
      ? `${Number(talentoId)}:${Number(vagaId)}`
      : candidatura.candidaturaId != null || candidatura.id != null
        ? `candidatura:${candidatura.candidaturaId ?? candidatura.id}`
        : null;
    if (!chave || vistos.has(chave)) return false;
    vistos.add(chave);
    return true;
  });
}

async function carregarCandidaturasRecebidasAdmin() {
  const alvo = document.getElementById("candidaturas-recebidas-admin");
  if (!alvo || !sessaoAtual || sessaoAtual.role !== "admin") return;
  if (!apiOnline) {
    alvo.innerHTML = '<p class="muted-sm">Não foi possível carregar as candidaturas porque a API está indisponível.</p>';
    return;
  }
  try {
    const resp = await apiFetch("/api/vagas");
    if (!resp.ok) {
      const erro = await resp.json().catch(() => ({}));
      throw new Error(erro.erro || `Falha ao listar vagas (${resp.status}).`);
    }
    const vagas = await resp.json();
    if (!Array.isArray(vagas)) throw new Error("A API retornou uma lista de vagas inválida.");
    const blocos = [];
    for (const v of vagas) {
      const r = await apiFetch(`/api/candidaturas/vaga?vaga=${v.id}`);
      if (!r.ok) {
        const erro = await r.json().catch(() => ({}));
        throw new Error(erro.erro || `Falha ao listar candidaturas da vaga ${v.id} (${r.status}).`);
      }
      const lista = deduplicarCandidaturas(await r.json(), v.id);
      if (lista.length) blocos.push({ vaga: v, lista });
    }
    if (!blocos.length) {
      alvo.innerHTML = '<p class="muted-sm">Nenhuma candidatura recebida ainda. Quando um talento se candidatar, ela aparece aqui.</p>';
      return;
    }
    sincronizarKanbanComCandidaturas(blocos);
    alvo.innerHTML = blocos.map(({ vaga, lista }) => `
      <div class="drawer-box" style="padding:12px;margin-bottom:10px">
        <div class="card-top-row">
          <div>
            <strong>${escaparHtml(vaga.titulo)}</strong>
            <p class="muted-sm" style="margin:2px 0 0">${escaparHtml(vaga.empresa || "")} · ${escaparHtml(vaga.municipio || "")} · ${lista.length} candidatura${lista.length === 1 ? "" : "s"}</p>
          </div>
          <button class="btn-outline-sm" onclick="verCandidatosDaVaga(${vaga.id})">Ver na triagem →</button>
        </div>
        ${lista.map((c) => linhaCandidatoHTML(c, vaga, false)).join("")}
      </div>`).join("");
  } catch (error) {
    console.error("Falha ao carregar candidaturas do Admin:", error);
    alvo.innerHTML = `<p class="muted-sm">Falha ao carregar candidaturas: ${escaparHtml(error.message || "erro inesperado")}.</p>`;
  }
}

async function carregarCandidaturasRecebidas() {
  const alvo = document.getElementById("candidaturas-recebidas");
  if (!alvo) return;
  if (!sessaoAtual || (sessaoAtual.role !== "recrutador" && sessaoAtual.role !== "admin") || !apiOnline) {
    alvo.innerHTML = '<p class="muted-sm">Entre como recrutador (ou admin) para ver as candidaturas recebidas.</p>';
    return;
  }
  try {
    const resp = await apiFetch("/api/vagas");
    if (!resp.ok) throw new Error("vagas");
    const vagas = await resp.json();
    const minhas = vagasPermitidasParaSessao(vagas);
    const todosBlocos = [];
    for (const v of minhas) {
      let lista = [];
      const r = await apiFetch(`/api/candidaturas/vaga?vaga=${v.id}`);
      if (r.ok) {
        const dados = await r.json().catch(() => []);
        if (Array.isArray(dados)) lista = deduplicarCandidaturas(dados, v.id);
      }
      if (!lista.length) {
        const rr = await apiFetch("/api/ranking?vaga=" + v.id);
        if (rr.ok) {
          const rank = await rr.json().catch(() => []);
          lista = deduplicarCandidaturas((Array.isArray(rank) ? rank : []).filter((x) => x.candidatou)
            .map((x) => ({ vagaId: v.id, talentoId: x.talentoId, codigo: x.codigo, municipio: x.municipio,
                           xp: x.xp, status: "EM_ANALISE", data: "",
                           match: x.match, aderencia: x.aderencia, competencias: x.competencias,
                           ia: x.ia })), v.id);
        }
      }
      if (!lista.length) continue;
      todosBlocos.push({ vaga: v, lista });
    }
    const blocos = todosBlocos.map(({ vaga, lista }) => ({
      vaga,
      lista: lista.filter((c) => !["APROVADA", "RECUSADA"].includes(String(c.status || "").toUpperCase()))
    })).filter((bloco) => bloco.lista.length);
    CANDIDATURAS_RECEBIDAS = blocos;
    sincronizarKanbanComCandidaturas(todosBlocos);
    atualizarFunilRecrutador();
    if (!blocos.length) {
      alvo.innerHTML = '<p class="muted-sm">Nenhuma candidatura recebida ainda. Quando um talento se candidatar a uma vaga da sua empresa, ela aparece aqui.</p>';
      return;
    }
    alvo.innerHTML = blocos.map(({ vaga, lista }) => `
      <div class="drawer-box" style="padding:12px;margin-bottom:10px">
        <div class="card-top-row">
          <div>
            <strong>${escaparHtml(vaga.titulo)}</strong>
            <p class="muted-sm" style="margin:2px 0 0">${escaparHtml(vaga.municipio || "")} · ${lista.length} candidatura${lista.length === 1 ? "" : "s"}</p>
          </div>
          <button class="btn-outline-sm" onclick="verCandidatosDaVaga(${vaga.id})">Ver na triagem →</button>
        </div>
        ${lista.map((c) => linhaCandidatoHTML(c, vaga, true)).join("")}
      </div>`).join("");
  } catch (e) {
    alvo.innerHTML = '<p class="muted-sm">Não foi possível carregar as candidaturas agora. Tente "Atualizar".</p>';
  }
}

function verCandidatosDaVaga(vagaId) {
  trocarAbaRecrutador("triagem");
  vagaRankingId = Number(vagaId);
  const sel = document.getElementById("select-vaga-ranking");
  if (sel) sel.value = String(vagaId);
  renderRanking();
}

function linkEntregaHtml(url) {
  const valor = String(url || "").trim();
  try {
    const parsed = new URL(valor);
    if (parsed.protocol === "http:" || parsed.protocol === "https:") {
      return `<a href="${escaparHtml(parsed.href)}" target="_blank" rel="noopener noreferrer">${escaparHtml(valor)}</a>`;
    }
  } catch (_) {}
  return escaparHtml(valor || "Link não informado.");
}

async function abrirDetalhesCandidato(vagaId, talentoId) {
  abrirModal('<h3>Carregando detalhes anônimos…</h3><p class="muted-sm">Buscando competências, trilhas e entregas.</p>');
  try {
    const resposta = await apiFetch(`/api/candidaturas/detalhes?vagaId=${encodeURIComponent(vagaId)}&talentoId=${encodeURIComponent(talentoId)}`);
    const dados = await resposta.json().catch(() => ({}));
    if (!resposta.ok) throw new Error(dados.erro || dados.message || "Não foi possível carregar os detalhes.");
    const listar = (itens, render, vazio) => Array.isArray(itens) && itens.length
      ? `<ul class="muted-sm" style="line-height:1.7">${itens.map(render).join("")}</ul>`
      : `<p class="muted-sm">${vazio}</p>`;
    const competenciasValidadas = listar(dados.competenciasValidadas,
      (c) => `<li><strong>${escaparHtml(c.nome)}</strong> · ${escaparHtml(c.proficiencia)}% · validada</li>`,
      "Nenhuma competência validada registrada.");
    const competenciasPendentes = listar(dados.competenciasPendentes,
      (c) => `<li>${escaparHtml(c.nome)} · pendente/faltante para esta vaga</li>`,
      "Nenhuma competência exigida está faltando.");
    const trilhasIniciadas = listar(dados.trilhasIniciadas,
      (t) => `<li>${escaparHtml(t.titulo)} · iniciada</li>`,
      "Nenhuma trilha iniciada registrada.");
    const trilhasConcluidas = listar(dados.trilhasConcluidas,
      (t) => `<li>${escaparHtml(t.titulo)} · concluída</li>`,
      "Nenhuma trilha concluída registrada.");
    const podeRevisarEntregas = sessaoAtual && ["recrutador", "admin"].includes(sessaoAtual.role);
    const desafios = listar(dados.desafios,
      (d) => {
        const pendente = String(d.status || "").toUpperCase() === "PENDENTE";
        const idSubmissao = Number(d.id);
        const acoes = podeRevisarEntregas && pendente && Number.isInteger(idSubmissao) && idSubmissao > 0
          ? `<div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:8px">
              <button class="btn-primary-sm" onclick="aprovarEntregaReal(${idSubmissao}, ${Number(vagaId)}, ${Number(talentoId)})">Aprovar e creditar XP</button>
              <button class="btn-outline-sm" onclick="reprovarEntregaReal(${idSubmissao}, ${Number(vagaId)}, ${Number(talentoId)})">Reprovar entrega</button>
            </div>`
          : "";
        return `<li><strong>${escaparHtml(d.titulo)}</strong> · ${escaparHtml(d.status || "PENDENTE")}
          <br>Entrega: ${linkEntregaHtml(d.url)}
          ${d.notaIA != null ? `<br>Nota da pré-validação: ${escaparHtml(d.notaIA)}/100` : "<br>Nota da pré-validação: não registrada"}
          <br>Feedback: ${escaparHtml(d.feedbackIA || "Ainda não registrado")}
          ${d.resumo ? `<br>Resumo: ${escaparHtml(d.resumo)}` : ""}${acoes}</li>`;
      },
      "Nenhum desafio entregue registrado.");
    const ia = dados.ia || {};
    abrirModal(`
      <span class="pill-green-soft">${escaparHtml(dados.codigo || "Perfil anônimo")}</span>
      <h2 style="margin:10px 0 4px">Detalhes da candidatura</h2>
      <p class="muted-sm">${escaparHtml(dados.municipio || "Cidade não informada")} · ${escaparHtml(dados.xp ?? 0)} XP · Skill Match ${escaparHtml(fmtPct(dados.match ?? 0))}%</p>
      <h3>Competências validadas</h3>${competenciasValidadas}
      <h3>Competências pendentes para a vaga</h3>${competenciasPendentes}
      <h3>Trilhas iniciadas</h3>${trilhasIniciadas}
      <h3>Trilhas concluídas</h3>${trilhasConcluidas}
      <h3>Desafios entregues</h3>${desafios}
      <h3>Recomendação da IA para esta vaga</h3>
      <p><strong>${escaparHtml(ia.recomendacao || "Sem recomendação registrada")}</strong></p>
      <p class="muted-sm">${escaparHtml(ia.resumo || "")}</p>
      ${listar(ia.fortes, (ponto) => `<li>${escaparHtml(ponto)}</li>`, "Sem pontos fortes registrados.")}
      ${listar(ia.fracos, (ponto) => `<li>${escaparHtml(ponto)}</li>`, "Sem lacunas registradas.")}
      <p class="muted-sm">Triagem às cegas: nome, foto, gênero, e-mail, telefone e CEP não são exibidos antes da entrevista.</p>
    `);
  } catch (error) {
    abrirModal(`<h3>Não foi possível carregar os detalhes</h3><p class="muted-sm">${escaparHtml(error.message)}</p>`);
  }
}

async function carregarFilaEntregas() {
  const alvo = document.getElementById("fila-entregas-admin");
  if (!alvo || !sessaoAtual || !["admin", "recrutador"].includes(sessaoAtual.role) || !apiOnline) return;
  try {
    const resp = await apiFetch("/api/validacao/submissoes");
    if (!resp.ok) {
      const erro = await resp.json().catch(() => ({}));
      alvo.innerHTML = `<p class="muted-sm">${escaparHtml(erro.erro || erro.message || "Não foi possível carregar as entregas.")}</p>`;
      return;
    }
    const fila = await resp.json();
    FILA_ENTREGAS = Array.isArray(fila) ? fila : [];
    if (!FILA_ENTREGAS.length) {
      alvo.innerHTML = `<p class="muted-sm">${sessaoAtual.role === "recrutador"
        ? "Nenhuma entrega pendente de talentos candidatos às suas vagas."
        : "Nenhuma entrega esperando aprovação."}</p>`;
      return;
    }
    alvo.innerHTML = FILA_ENTREGAS.map((e) => `
      <div class="drawer-box" style="padding:12px;margin-bottom:10px">
        <div class="card-top-row">
          <strong>${escaparHtml(e.codigo || "—")} · ${escaparHtml(e.desafio || "Desafio")}</strong>
          <span class="badge-xp">+${e.xp || 0} XP</span>
        </div>
        <p class="muted-sm" style="margin:6px 0">${escaparHtml(e.resumo || "Sem resumo enviado.")}</p>
        <p class="muted-sm" style="margin:6px 0">Entrega: ${linkEntregaHtml(e.url)}</p>
        <div style="display:flex;gap:8px">
          <button class="btn-primary-sm" onclick="aprovarEntregaReal(${e.id})">Aprovar e liberar +${e.xp || 0} XP</button>
          <button class="btn-outline-sm" onclick="reprovarEntregaReal(${e.id})">Reprovar entrega</button>
          <button class="btn-outline-sm" onclick="carregarFilaEntregas()">Atualizar</button>
        </div>
      </div>`).join("");
  } catch (error) {
    alvo.innerHTML = `<p class="muted-sm">${escaparHtml(error.message || "Falha de conexão ao carregar entregas.")}</p>`;
  }
}

async function aprovarEntregaReal(submissaoId, vagaId, talentoId) {
  try {
    const resp = await apiFetch(`/api/validacao/submissoes/${submissaoId}/aprovar`, { method: "POST" });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
      mostrarToast(d.erro || "Não foi possível aprovar esta entrega.");
      return;
    }
    mostrarToast(d.mensagem || "Entrega aprovada: XP creditado.");
    await carregarFilaEntregas();
    await carregarRankingDaApi();
    renderTudo();
    if (vagaId && talentoId) await abrirDetalhesCandidato(vagaId, talentoId);
  } catch (_) {
    mostrarToast("Não foi possível aprovar agora. Tente de novo.");
  }
}

async function reprovarEntregaReal(submissaoId, vagaId, talentoId) {
  if (!window.confirm("Reprovar esta entrega? O XP não será concedido e o talento poderá enviar outra.")) return;
  try {
    const resp = await apiFetch(`/api/validacao/submissoes/${submissaoId}/reprovar`, { method: "POST" });
    const dados = await resp.json().catch(() => ({}));
    if (!resp.ok) {
      mostrarToast(dados.erro || dados.message || "Não foi possível reprovar esta entrega.");
      return;
    }
    mostrarToast(dados.mensagem || "Entrega reprovada. Nenhum XP foi creditado.");
    await carregarFilaEntregas();
    await carregarRankingDaApi();
    renderTudo();
    if (vagaId && talentoId) await abrirDetalhesCandidato(vagaId, talentoId);
  } catch (error) {
    mostrarToast(error.message || "Não foi possível reprovar a entrega.");
  }
}

function renderEntregasRecrutador() {
  carregarFilaEntregas();
  carregarCandidaturasRecebidas();
  const el = document.getElementById("entregas-recrutador");
  if (!el) return;
  el.innerHTML = "";
}

function trocarAbaRecrutador(tab) {
  document.querySelectorAll(".rtab-pane").forEach((p) => p.classList.add("hidden"));
  const pane = document.getElementById("rtab-" + tab);
  if (pane) pane.classList.remove("hidden");
  renderEntregasRecrutador();
  if (tab === "triagem") renderRanking();

  document.querySelectorAll(".tab-pill").forEach((b) => {
    b.classList.toggle("ativo", b.dataset.rtab === tab);
  });
}

function mudarVagaRanking(id) {
  const vagaId = Number(id);
  if (sessaoAtual && sessaoAtual.role === "recrutador"
      && !vagasPermitidasParaSessao().some((vaga) => Number(vaga.id) === vagaId)) return;
  vagaRankingId = vagaId;
  renderRanking();
  carregarRankingDaApi();
}

function toggleTheme() {
  const html = document.documentElement;
  const atual = html.getAttribute("data-theme") || "dark";
  const proximo = atual === "dark" ? "light" : "dark";
  html.setAttribute("data-theme", proximo);
  const btn = document.getElementById("btn-tema");
  if (btn) btn.textContent = proximo === "dark" ? "Tema claro" : "Modo escuro";
}

async function toggleNotif() {
  const area = document.getElementById("toast-area");
  const itens = await montarNotificacoes();
  if (!itens.length) {
    mostrarToast("Nenhuma novidade agora.");
    return;
  }
  if (!area) return;
  area.innerHTML = `
    <div class="toast-banner" style="max-width:380px">
      <strong style="display:block;margin-bottom:8px">Notificações</strong>
      ${itens.map((n) => `<div style="display:flex;gap:8px;padding:6px 0;border-top:1px solid rgba(148,163,184,.18)">
        <span>${n.icone || "•"}</span><span style="flex:1">${escaparHtml(n.texto)}</span>
      </div>`).join("")}
      <button class="btn-outline-sm" style="margin-top:10px" onclick="document.getElementById('toast-area').innerHTML=''">Fechar</button>
    </div>`;
}

async function montarNotificacoes() {
  const itens = [];
  if (!sessaoAtual || !apiOnline) return itens;
  try {
    if (sessaoAtual.role === "talento") {
      const resp = await apiFetch("/api/validacao/minhas-entregas");
      if (resp.ok) {
        const entregas = await resp.json();
        (Array.isArray(entregas) ? entregas : []).forEach((s) => {
          if (s.status === "APROVADO") {
            itens.push({ icone: "✅", texto: `Desafio aprovado${s.desafio ? ": " + s.desafio : ""}${s.xpGanho ? " (+" + s.xpGanho + " XP)" : ""}.` });
          } else if (s.status === "PENDENTE") {
            itens.push({ icone: "⏳", texto: `Entrega em análise${s.desafio ? ": " + s.desafio : ""}.` });
          }
        });
      }
    } else if (sessaoAtual.role === "admin") {
      const resp = await apiFetch("/api/admin/usuarios");
      if (resp.ok) {
        const usuarios = await resp.json();
        (Array.isArray(usuarios) ? usuarios : []).forEach((u) => {
          if (u.exclusaoSolicitada) itens.push({ icone: "🗑", texto: `Exclusão pedida por ${u.email}: conclua em Usuários.` });
        });
      }
    }
  } catch (_) {}
  return itens.slice(0, 8);
}

function mostrarToast(texto) {
  const area = document.getElementById("toast-area");
  if (!area) return;
  area.innerHTML = `
    <div class="toast-banner">
      <span>${texto}</span>
      <button class="btn-outline-sm" onclick="this.parentElement.remove()">Fechar</button>
    </div>
  `;
}

function abrirModal(html) {
  document.getElementById("modal-box").innerHTML =
    html + `<div style="margin-top:16px;text-align:right"><button class="btn-outline-sm" onclick="fecharModal()">Fechar</button></div>`;
  document.getElementById("modal").classList.remove("hidden");
}

function fecharModal() {
  document.getElementById("modal").classList.add("hidden");
}

document.addEventListener("keydown", (event) => {
  if (event.key === "Escape") fecharDesafioModal();
});
window.addEventListener("resize", () => {
  if (window.innerWidth > 900) fecharDesafioModal();
});
document.addEventListener("DOMContentLoaded", inicializar);

function vagaQueMaisCombina() {
  const ativo = obterTalentoAtivo();
  return [...DATA.vagas].sort((a, b) => aderenciaVaga(ativo, b) - aderenciaVaga(ativo, a))[0];
}

async function explicarMatchIA() {
  const ativo = obterTalentoAtivo();
  const comps = (ativo.competencias || []).map((c) => `${c.nome} ${c.proficiencia}`);
  const concluidas = ativo.trilhasIds || [];
  const saida = document.getElementById("ia-match-resultado");
  if (!comps.length && !concluidas.length) {
    if (saida) {
      saida.innerHTML = `<div class="drawer-box">
        <strong>🤖 Por que você combina</strong>
        <p class="muted-sm" style="margin-top:8px">Ainda não há critérios seus para analisar: você não tem
        competência validada nem trilha concluída. Faça uma trilha e entregue o desafio na Arena — quando o
        administrador aprovar, o XP e a competência entram no seu perfil e a explicação passa a ser baseada neles.</p>
      </div>`;
    }
    return;
  }
  const vaga = vagaQueMaisCombina();
  const proxima =
    DATA.trilhas.find((tr) => !concluidas.includes(tr.id) && (vaga.trilhasRelacionadas || []).includes(tr.id)) ||
    DATA.trilhas.find((tr) => !concluidas.includes(tr.id));
  let texto = `Você combina com "${vaga.titulo}" (${aderenciaVaga(ativo, vaga)}% de aderência) porque validou ${comps.join(", ")} e concluiu ${concluidas.length} trilhas. Próxima trilha adaptativa recomendada: ${proxima ? proxima.titulo : "—"}, para fortalecer as competências que a vaga pede.`;
  let fonte = "roteiro da plataforma";
  if (apiOnline) {
    try {
      const resp = await apiFetch("/api/explicar-match", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          codigo: ativo.codigo,
          competencias: comps,
          trilhasConcluidas: concluidas.length,
          vaga: vaga.titulo,
          aderencia: aderenciaVaga(ativo, vaga),
          proximaTrilha: proxima?.titulo
        })
      });
      if (resp.ok) {
        const d = await resp.json();
        texto = d.explicacao || texto;
        fonte = d.fonte || fonte;
      }
    } catch (_) {}
  }
  if (saida) saida.innerHTML = `<div class="drawer-box"><strong>🤖 Por que você combina (${fonte})</strong><p class="muted-sm" style="margin-top:8px">${texto}</p>
     <p class="muted-sm">Trilha adaptativa: comece por <strong>${proxima ? proxima.titulo : "—"}</strong>${proxima?.youtube ? ` · <a href="${proxima.youtube}" target="_blank" rel="noopener">vídeo de apoio</a>` : ""} e entregue o desafio dela na Arena.</p></div>`;
}

function mostrarCertificado() {
  const ativo = obterTalentoAtivo();
  const aprovadas = submissoesHistorico.filter((s) => s.status === "Aprovado");
  const verificacao = `VerdeHubSkills|${ativo.codigo}|${(ativo.competencias || []).map((c) => c.nome + ":" + c.proficiencia).join(",")}|XP:${ativo.xp}`;
  const qr = "https://api.qrserver.com/v1/create-qr-code/?size=160x160&data=" + encodeURIComponent(verificacao);
  document.getElementById("certificado-resultado").innerHTML = `<div class="drawer-box"><strong>Certificado verificável de competência comprovada</strong>
     <p class="muted-sm" style="margin-top:8px">${ativo.codigo} · ${ativo.xp} XP · Competências validadas: ${(ativo.competencias || []).map((c) => c.nome + " " + c.proficiencia).join(", ")}</p>
     <p class="muted-sm">Entregas aprovadas: ${aprovadas.map((s) => "Desafio " + s.desafioId).join(", ") || "nenhuma ainda"}</p>
     <img src="${qr}" alt="QR code de verificação" width="160" height="160" style="background:#fff;padding:8px;border-radius:8px" />
     <p class="muted-sm">A empresa escaneia o QR e confere código, competências e entregas aprovadas, mesmo fora da plataforma.</p></div>`;
}

let FONTE_ENTREVISTA = "critérios da plataforma";

async function entrevistaSimuladaIA() {
  const vaga = vagaQueMaisCombina();
  let perguntas = [
    `Conte como você aplicaria suas competências validadas na vaga de ${vaga.titulo}.`,
    "Descreva uma entrega prática sua, com métrica e resultado.",
    "Qual trilha você faria a seguir para aumentar seu match, e por quê?"
  ];
  let fonte = "critérios";
  if (apiOnline) {
    try {
      const resp = await apiFetch("/api/entrevista-simulada", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ vaga: vaga.titulo })
      });
      if (resp.ok) {
        const d = await resp.json();
        perguntas = d.perguntas || perguntas;
        fonte = d.fonte === "Gemini" ? "IA Gemini" : "roteiro da plataforma";
        FONTE_ENTREVISTA = d.fonte === "Gemini" ? "IA Gemini" : "critérios da plataforma";
      }
    } catch (_) {}
  }
  document.getElementById("entrevista-resultado").innerHTML = `<div class="drawer-box"><strong>Entrevista simulada — ${fonte}</strong><br><span class="muted-sm">Vaga: ${vaga.titulo}</span>
     <ol class="compact-steps" style="margin-top:8px">${perguntas.map((q) => `<li>${q}</li>`).join("")}</ol>
     <textarea id="entrevista-resposta" rows="3" placeholder="Escreva sua resposta para a primeira pergunta..." style="width:100%;margin-top:8px"></textarea>
     <button class="btn-primary-sm" style="margin-top:8px" onclick="avaliarRespostaEntrevista()">Avaliar minha resposta</button>
     <div id="entrevista-feedback" style="margin-top:10px"></div></div>`;
}

function avaliarRespostaEntrevista() {
  const texto = (document.getElementById("entrevista-resposta")?.value || "").trim();
  if (texto.length < 20) {
    document.getElementById("entrevista-feedback").innerHTML =
      '<p class="muted-sm">Escreva sua resposta na caixa acima para receber a devolutiva.</p>';
    return;
  }
  const temMetrica = /\d/.test(texto);
  const palavras = texto.toLowerCase().match(/[a-zà-ÿ]{3,}/g) || [];
  const comVogal = palavras.filter((p) => /[aeiouáéíóú]/.test(p)).length;
  const palavrasChave = ["entrega", "resultado", "metrica", "indicador", "competencia", "vaga", "desafio", "trilha", "projeto", "consumo", "energia", "dados", "equipe", "cliente", "processo"];
  const temConteudo = palavrasChave.some((k) => texto.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "").includes(k));
  const semSentido = palavras.length < 8 || comVogal / Math.max(1, palavras.length) < 0.6 || !temConteudo;
  const feedback = semSentido
    ? "Resposta sem conteúdo avaliável. Escreva frases completas contando sua entrega, com métrica e resultado."
    : texto.length < 60
      ? "Resposta curta. Detalhe a entrega, a métrica e o resultado."
      : temMetrica
        ? "Boa resposta: tem contexto e métrica. Feche ligando a entrega à vaga."
        : "Boa estrutura, mas faltou métrica numérica para comprovar o resultado.";
  document.getElementById("entrevista-feedback").innerHTML =
    `<p class="muted-sm">Devolutiva (${FONTE_ENTREVISTA}): ${feedback}</p>`;
}

function publicarDesafioReal() {
  const titulo = document.getElementById("desafio-real-titulo")?.value.trim();
  if (!titulo) {
    mostrarToast("Escreva o desafio real da empresa.");
    return;
  }
  const novoId = Math.max(...DATA.desafios.map((d) => d.id)) + 1;
  DATA.desafios.unshift({
    id: novoId,
    titulo,
    descricao: "Desafio real publicado pela empresa. Entregue a solução como prova de trabalho.",
    trilhaId: 1,
    xpRecompensa: 50,
    nivel: "Avançado",
    duracao: "60 min",
    categoria: "Empresa",
    status: "Pendente"
  });
  mostrarToast(`Desafio real ${novoId} publicado na Arena: ${titulo}`);
  if (typeof renderDesafios === "function") renderDesafios();
}