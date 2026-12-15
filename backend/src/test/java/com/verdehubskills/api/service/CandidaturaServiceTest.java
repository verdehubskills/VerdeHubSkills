package com.verdehubskills.api.service;

import com.verdehubskills.api.model.Candidatura;
import com.verdehubskills.api.model.Talento;
import com.verdehubskills.api.model.Vaga;
import com.verdehubskills.api.repository.CandidaturaRepository;
import com.verdehubskills.api.repository.DesafioRepository;
import com.verdehubskills.api.repository.RecrutadorRepository;
import com.verdehubskills.api.repository.SolicitacaoEntrevistaRepository;
import com.verdehubskills.api.repository.SubmissaoDesafioRepository;
import com.verdehubskills.api.repository.TalentoCompetenciaRepository;
import com.verdehubskills.api.repository.TalentoRepository;
import com.verdehubskills.api.repository.TalentoTrilhaRepository;
import com.verdehubskills.api.repository.TrilhaRepository;
import com.verdehubskills.api.repository.UsuarioRepository;
import com.verdehubskills.api.repository.VagaCompetenciaRepository;
import com.verdehubskills.api.repository.VagaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CandidaturaServiceTest {

    @Mock private CandidaturaRepository candidaturaRepository;
    @Mock private VagaRepository vagaRepository;
    @Mock private TalentoRepository talentoRepository;
    @Mock private TalentoCompetenciaRepository talentoCompetenciaRepository;
    @Mock private TalentoTrilhaRepository talentoTrilhaRepository;
    @Mock private TrilhaRepository trilhaRepository;
    @Mock private SubmissaoDesafioRepository submissaoDesafioRepository;
    @Mock private DesafioRepository desafioRepository;
    @Mock private VagaCompetenciaRepository vagaCompetenciaRepository;
    @Mock private RecrutadorRepository recrutadorRepository;
    @Mock private SolicitacaoEntrevistaRepository solicitacaoEntrevistaRepository;
    @Mock private ConsentimentoService consentimentoService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ValidacaoIaService validacaoIaService;

    private CandidaturaService service;

    @BeforeEach
    void setUp() {
        service = new CandidaturaService(candidaturaRepository, vagaRepository, talentoRepository,
                talentoCompetenciaRepository, talentoTrilhaRepository, trilhaRepository,
                submissaoDesafioRepository, desafioRepository, vagaCompetenciaRepository,
                recrutadorRepository, solicitacaoEntrevistaRepository, consentimentoService,
                usuarioRepository, validacaoIaService);
    }

    @Test
    void exposesCandidateNameOnlyAfterInterviewRequest() {
        Vaga vaga = new Vaga();
        vaga.setId(10);
        vaga.setTituloCargo("Vaga de teste");
        vaga.setMunicipio("Canoas");
        vaga.setModalidade("remoto");

        Talento talento = new Talento();
        talento.setId(2);
        talento.setCodigoAnonimo("TALENTO-#002");
        talento.setNomeCompleto("Talento de teste");
        talento.setEmail("talento@example.test");
        talento.setMunicipio("Canoas");

        Candidatura candidatura = new Candidatura();
        candidatura.setId(1);
        candidatura.setTalentoId(2);
        candidatura.setVagaId(10);

        when(vagaRepository.findById(10)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.findByVagaId(10)).thenReturn(List.of(candidatura));
        when(talentoRepository.findById(2)).thenReturn(Optional.of(talento));
        when(talentoCompetenciaRepository.findByTalentoId(2)).thenReturn(List.of());
        when(talentoTrilhaRepository.findByTalentoId(2)).thenReturn(List.of());

        Map<String, Object> beforeInterview = service.daVaga(10).get(0);
        assertFalse(beforeInterview.containsKey("nomeDesbloqueado"));
        assertFalse(beforeInterview.containsKey("emailDesbloqueado"));

        candidatura.setEntrevistaSolicitada(true);
        Map<String, Object> afterInterview = service.daVaga(10).get(0);
        assertTrue(afterInterview.containsKey("nomeDesbloqueado"));
        assertEquals("Talento de teste", afterInterview.get("nomeDesbloqueado"));
        assertEquals("talento@example.test", afterInterview.get("emailDesbloqueado"));
    }
}
