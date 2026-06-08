package br.com.together.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ImgBBService {

    private static final Logger logger = LoggerFactory.getLogger(ImgBBService.class);

    @Value("${api.imgbb.key}")
    private String apiKey;

    @Value("${api.imgbb.url}")
    private String apiUrl;

    public String uploadImagem(MultipartFile file) throws IOException {
        logger.info("Iniciando upload de imagem | arquivo={} | tamanho={} bytes",
                file.getOriginalFilename(), file.getSize());

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("key", apiKey);
        body.add("image", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename() != null ? file.getOriginalFilename() : "imagem.jpg";
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            String response = restTemplate.postForObject(apiUrl, requestEntity, String.class);
            String url = extrairUrlDoJson(response);
            logger.info("Upload concluído com sucesso | url={}", url);
            return url;
        } catch (Exception e) {
            logger.error("Falha ao comunicar com ImgBB | erro={}", e.getMessage());
            throw new RuntimeException("Falha ao comunicar com ImgBB: " + e.getMessage());
        }
    }

    private String extrairUrlDoJson(String jsonResponse) {
        logger.debug("Processando resposta do ImgBB");
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);

            JsonNode dataNode = root.path("data");
            if (dataNode.isMissingNode()) {
                logger.error("Resposta do ImgBB sem campo 'data' | resposta={}", jsonResponse);
                throw new RuntimeException("Erro no upload: " + jsonResponse);
            }

            String url = dataNode.path("url").asText();
            logger.debug("URL extraída com sucesso | url={}", url);
            return url;

        } catch (Exception e) {
            logger.error("Erro ao processar resposta do ImgBB | erro={}", e.getMessage());
            throw new RuntimeException("Erro ao processar resposta do ImgBB", e);
        }
    }

    public void deletarImagemPorUrl(String url) {
        logger.info("Iniciando deleção de imagem no ImgBB | url={}", url);

        String[] partes = url.replace("https://i.ibb.co/", "").split("/");
        if (partes.length < 1 || partes[0].isBlank()) {
            logger.warn("URL do ImgBB inválida para deletar | url={}", url);
            return;
        }

        String imageId = partes[0];
        String endpoint = "https://api.imgbb.com/1/image/" + imageId + "?key=" + apiKey;

        logger.debug("Chamando endpoint de deleção | imageId={}", imageId);

        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.delete(endpoint);
            logger.info("Imagem deletada com sucesso no ImgBB | imageId={}", imageId);
        } catch (Exception e) {
            logger.warn("Falha ao deletar imagem no ImgBB | imageId={} | erro={}", imageId, e.getMessage());
        }
    }
}