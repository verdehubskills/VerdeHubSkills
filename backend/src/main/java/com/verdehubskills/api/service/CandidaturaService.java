package com.verdehubskills.api.service;

import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.Candidatura;
import com.verdehubskills.api.model.Talento;
import com.verdehubskills.api.model.Vaga;
import com.verdehubskills.api.repository.CandidaturaRepository;
import com.verdehubskills.api.repository.TalentoRepository;
import com.verdehubskills.api.repository.VagaRepository;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Candidatura do talento à vaga. É o elo que faltava entre o site e a triagem:
 * o talento se candidata, o recrutador vê a candidatura no painel da vaga dele.
 */
@Service
public class CandidaturaService {

    private final CandidaturaRepository candidaturaRepository;
    private final VagaRepository vagaRepository;
    private final TalentoRepository talentoRepository;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
                              VagaRepository vagaRepository,
                              TalentoRepository talentoRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.vagaRepository = vagaRepository;
        this.talentoRepository = talentoRepository;
    }

    /** O talento se candidata: uma vez por vaga, e nunca com perfil bloqueado. */
    @Transactional
    public Map<String, Object> candidatar(UsuarioAutenticado quem, Integer vagaId) {
        if (quem == null || !quem.isTalento() || quem.talentoId() == null) {
            throw new AcessoNegadoException("Só o talento se candidata a uma vaga.");
        }
        if (vagaId == null) throw new IllegalArgumentException("Informe a vaga.");
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada."));
        Talento t = talentoRepository.findById(quem.talentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        if ("BLOQUEADO".equalsIgnoreCase(t.getStatusModeracao())) {
            throw new IllegalArgumentException("Seu perfil esta bloqueado na conferencia: "
                    + "corrija os dados e aguarde a liberacao.");
        }
        if (candidaturaRepository.existsByTalentoIdAndVagaId(quem.talentoId(), vagaId)) {
            throw new IllegalArgumentException("Você já se candidatou a esta vaga.");
        }
        Candidatura c = new Candidatura();
        c.setTalentoId(quem.talentoId());
        c.setVagaId(vagaId);
        candidaturaRepository.save(c);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sucesso", true);
        m.put("mensagem", "Candidatura enviada para a vaga " + vaga.getTituloCargo() + ".");
        m.put("candidaturaId", c.getId());
        return m;
    }

    /** Triagem: candidaturas de uma vaga, só código/cidade/XP — nunca nome ou foto. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> daVaga(Integer vagaId) {
        return candidaturaRepository.findByVagaId(vagaId).stream().map(c -> {
            Talento t = talentoRepository.findById(c.getTalentoId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("candidaturaId", c.getId());
            m.put("talentoId", c.getTalentoId());
            m.put("codigo", t != null ? t.getCodigoAnonimo() : "");
            m.put("municipio", t != null ? t.getMunicipio() : "");
            m.put("xp", t != null && t.getNivelXp() != null ? t.getNivelXp() : 0);
            m.put("status", c.getStatus());
            m.put("data", c.getDataCandidatura() != null ? c.getDataCandidatura().toString() : "");
            return m;
        }).toList();
    }

    /** Candidaturas do próprio talento (tela "Candidaturas"). */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> minhas(UsuarioAutenticado quem) {
        if (quem == null || quem.talentoId() == null) return List.of();
        return candidaturaRepository.findByTalentoId(quem.talentoId()).stream().map(c -> {
            Vaga v = vagaRepository.findById(c.getVagaId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("vagaId", c.getVagaId());
            m.put("vaga", v != null ? v.getTituloCargo() : "");
            m.put("municipio", v != null ? v.getMunicipio() : "");
            m.put("status", c.getStatus());
            m.put("data", c.getDataCandidatura() != null ? c.getDataCandidatura().toString() : "");
            return m;
        }).toList();
    }
}
