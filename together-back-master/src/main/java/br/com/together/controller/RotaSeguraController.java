package br.com.together.controller;

import br.com.together.dto.RotaPlanejadaDTO;
import br.com.together.dto.response.IniciarRotaResponse;
import br.com.together.dto.response.PlanejarRotaSeguraResponse;
import br.com.together.dto.RotaSeguraDTO;
import br.com.together.request.IniciarRotaRequest;
import br.com.together.request.PlanejarRotaSeguraRequest;
import br.com.together.service.RotaSeguraService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/safe-routes")
public class RotaSeguraController {

    @Autowired
    private RotaSeguraService rotaSeguraService;

    //UC52 - Planejar rota segura (salva no banco)
    @PostMapping("/plan")
    public ResponseEntity<PlanejarRotaSeguraResponse> planejarRota(
            @RequestBody @Valid PlanejarRotaSeguraRequest request
    ) {
        PlanejarRotaSeguraResponse resposta = rotaSeguraService.planejarRota(request);
        return ResponseEntity.ok(resposta);
    }

    //UC52 - Listar rotas planejadas pendentes da usuária
    @GetMapping("/planned")
    public ResponseEntity<List<RotaPlanejadaDTO>> listarRotasPlanejadas() {
        List<RotaPlanejadaDTO> rotas = rotaSeguraService.listarRotasPlanejadas();
        return ResponseEntity.ok(rotas);
    }

    //UC52 - Iniciar rota planejada
    @PostMapping("/start")
    public ResponseEntity<IniciarRotaResponse> iniciarRotaSegura(
            @RequestBody @Valid IniciarRotaRequest request
    ) {
        IniciarRotaResponse resposta = rotaSeguraService.iniciarRota(request.getRotaPlanejadaId());
        return ResponseEntity.ok(resposta);
    }
}