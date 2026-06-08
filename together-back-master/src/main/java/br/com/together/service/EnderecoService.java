package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnderecoService {

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Transactional
    public EnderecoDTO criarEndereco(EnderecoRequest request) {
        Endereco endereco = new Endereco();

        endereco.setLogradouro(request.getLogradouro());
        endereco.setNumero(request.getNumero());
        endereco.setBairro(request.getBairro());
        endereco.setCidade(request.getCidade());
        endereco.setEstado(request.getEstado());
        endereco.setPais(request.getPais());
        endereco.setCep(request.getCep());

        enderecoRepository.save(endereco);

        return new EnderecoDTO(endereco);
    }

    @Transactional(readOnly = true)
    public EnderecoDTO buscarPorId(String id) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Endereço não encontrado"));

        return new EnderecoDTO(endereco);
    }

    @Transactional
    public EnderecoDTO atualizarEndereco(String id, EnderecoRequest request) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Endereço não encontrado"));

        endereco.setLogradouro(request.getLogradouro());
        endereco.setNumero(request.getNumero());
        endereco.setBairro(request.getBairro());
        endereco.setCidade(request.getCidade());
        endereco.setEstado(request.getEstado());
        endereco.setPais(request.getPais());
        endereco.setCep(request.getCep());

        return new EnderecoDTO(endereco);
    }

    @Transactional
    public void deletarEndereco(String id) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Endereço não encontrado"));

        enderecoRepository.delete(endereco);
    }
}
