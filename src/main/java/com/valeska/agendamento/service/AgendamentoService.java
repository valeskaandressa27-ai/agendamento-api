package com.valeska.agendamento.service;

import com.valeska.agendamento.exception.ConflitoHorarioException;
import com.valeska.agendamento.model.Agendamento;
import com.valeska.agendamento.model.Cliente;
import com.valeska.agendamento.model.Servico;
import com.valeska.agendamento.model.StatusAgendamento;
import com.valeska.agendamento.repository.AgendamentoRepository;
import com.valeska.agendamento.repository.ClienteRepository;
import com.valeska.agendamento.repository.ServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;
    private final ServicoRepository servicoRepository;

    @Autowired
    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            ClienteRepository clienteRepository,
            ServicoRepository servicoRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.clienteRepository = clienteRepository;
        this.servicoRepository = servicoRepository;
    }

    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAll();
    }

    public Agendamento buscarPorId(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento nao encontrado: " + id));
    }

    /**
     * Recarrega cliente e servico do banco na mesma transacao antes de salvar.
     * Isso impede que IDs inexistentes cheguem ao INSERT e causem violacao de FK.
     */
    @Transactional
    public Agendamento criar(Agendamento novoAgendamento) {
        if (novoAgendamento.getCliente() == null || novoAgendamento.getCliente().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um cliente valido.");
        }
        if (novoAgendamento.getServico() == null || novoAgendamento.getServico().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um servico valido.");
        }
        if (novoAgendamento.getDataHoraInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a data e hora do agendamento.");
        }

        Long clienteId = novoAgendamento.getCliente().getId();
        Long servicoId = novoAgendamento.getServico().getId();

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente nao encontrado. Atualize a lista e selecione novamente."));
        Servico servico = servicoRepository.findById(servicoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Servico nao encontrado. Atualize a lista e selecione novamente."));

        novoAgendamento.setCliente(cliente);
        novoAgendamento.setServico(servico);
        novoAgendamento.setDataHoraFim(
                novoAgendamento.getDataHoraInicio().plusMinutes(servico.getDuracaoMinutos()));

        validarConflito(novoAgendamento);
        return agendamentoRepository.save(novoAgendamento);
    }

    public Agendamento cancelar(Long id) {
        Agendamento agendamento = buscarPorId(id);
        agendamento.setStatus(StatusAgendamento.CANCELADO);
        return agendamentoRepository.save(agendamento);
    }

    private void validarConflito(Agendamento novoAgendamento) {
        List<Agendamento> conflitos = agendamentoRepository.buscarConflitos(
                novoAgendamento.getDataHoraInicio(),
                novoAgendamento.getDataHoraFim(),
                StatusAgendamento.CANCELADO
        );

        if (!conflitos.isEmpty()) {
            throw new ConflitoHorarioException(
                    "Ja existe um agendamento nesse intervalo de horario. " +
                    "Escolha outro horario disponivel."
            );
        }
    }
}
