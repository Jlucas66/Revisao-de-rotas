package br.com.together.controller;

import br.com.together.dto.EnderecoRecenteDTO;
import br.com.together.dto.HomeDTO;
import br.com.together.dto.SecaoInformativaDTO;
import br.com.together.dto.UsuariaResumoDTO;
import br.com.together.model.Usuaria;
import br.com.together.service.EnderecoRecenteService;
import br.com.together.service.HomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HomeController {

    @Autowired
    private HomeService homeService;

    @Autowired
    private EnderecoRecenteService enderecoRecenteService;

    @GetMapping("/home")
    public ResponseEntity<HomeDTO> carregarHome() {
        HomeDTO resposta = homeService.carregarHome();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/users/me")
    public ResponseEntity<UsuariaResumoDTO> obterUsuariaLogada() {
        Usuaria usuaria = homeService.obterUsuariaLogada();
        UsuariaResumoDTO resposta = new UsuariaResumoDTO(
                usuaria.getId(),
                usuaria.getNome(),
                usuaria.getFotoPerfil()
        );
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/users/me/recent-addresses")
    public ResponseEntity<List<EnderecoRecenteDTO>> buscarEnderecosRecentes() {
        Usuaria usuaria = homeService.obterUsuariaLogada();
        List<EnderecoRecenteDTO> resposta = enderecoRecenteService.buscarEnderecosRecentes(usuaria);
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/home/info-sections")
    public ResponseEntity<List<SecaoInformativaDTO>> buscarSecoesInformativas() {
        List<SecaoInformativaDTO> resposta = homeService.buscarSecoesInformativas();
        return ResponseEntity.ok(resposta);
    }
}