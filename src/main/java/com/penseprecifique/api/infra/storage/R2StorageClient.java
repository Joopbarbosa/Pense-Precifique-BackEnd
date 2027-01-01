package com.penseprecifique.api.infra.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;

/**
 * Cliente pro bucket Cloudflare R2 (compatível S3) — DT-NOVA-4. Só fala com o bucket (upload/
 * remoção de objeto); validação de formato/tamanho (RN-NOVA-6) é responsabilidade do Service que
 * chama este cliente, nunca daqui — mesma separação já usada em {@code PdfMicroservicoClient}
 * (cliente HTTP burro, regra de negócio fica no módulo de domínio).
 *
 * <p>{@code forcePathStyle(true)} é obrigatório para R2 — sem isso o SDK monta a URL no formato
 * virtual-hosted-style ({@code bucket.endpoint}), que o R2 não resolve.
 */
@Component
@Slf4j
public class R2StorageClient {

    private final S3Client s3Client;
    private final String bucketName;
    private final String publicUrlBase;

    public R2StorageClient(
            @Value("${r2.habilitado:true}") boolean habilitado,
            @Value("${r2.access-key-id:}") String accessKeyId,
            @Value("${r2.secret-access-key:}") String secretAccessKey,
            @Value("${r2.endpoint:}") String endpoint,
            @Value("${r2.bucket-name:}") String bucketName,
            @Value("${r2.public-url:}") String publicUrl) {
        this.bucketName = bucketName;
        this.publicUrlBase = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        if (!habilitado) {
            // #733 — ambiente sem bucket: sobe sem credenciais; upload recusa com mensagem clara e remoção é ignorada.
            log.warn("R2 desabilitado (R2_HABILITADO=false): envio de foto indisponível neste ambiente.");
            this.s3Client = null;
            return;
        }
        if (accessKeyId.isBlank() || secretAccessKey.isBlank() || endpoint.isBlank() || bucketName.isBlank() || publicUrl.isBlank()) {
            throw new IllegalStateException("R2 habilitado exige R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, R2_ENDPOINT, "
                    + "R2_BUCKET_NAME e R2_PUBLIC_URL (ou defina R2_HABILITADO=false).");
        }
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                .forcePathStyle(true)
                .httpClient(UrlConnectionHttpClient.create())
                .build();
    }

    /** Sobe o objeto e devolve a URL pública ({@code r2.public-url + "/" + key}). */
    public String upload(String key, byte[] conteudo, String contentType) {
        if (s3Client == null) {
            throw new com.penseprecifique.api.shared.exception.BusinessException(
                    "Envio de foto desabilitado neste ambiente.");
        }
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(contentType)
                        .build(),
                RequestBody.fromBytes(conteudo));
        return publicUrlBase + "/" + key;
    }

    /** Melhor esforço — remoção de objeto antigo nunca deve derrubar a requisição de troca/edição. */
    public void deletarPorUrl(String url) {
        if (s3Client == null || url == null || publicUrlBase.isEmpty() || !url.startsWith(publicUrlBase)) return;
        String key = url.substring(publicUrlBase.length() + 1);
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(key).build());
        } catch (Exception e) {
            log.warn("Falha ao remover objeto antigo do R2 (key={}): {}", key, e.getMessage());
        }
    }

    /**
     * Copia o objeto de {@code urlOrigem} para {@code keyDestino} dentro do mesmo bucket e devolve a URL pública
     * da cópia, ou {@code null} se a origem não é deste bucket ou a cópia falhar (melhor esforço — a duplicação
     * de um cadastro nunca deve cair por causa da foto). Cópia própria evita que apagar a foto de um lado
     * quebre o outro.
     */
    public String copiarPorUrl(String urlOrigem, String keyDestino) {
        if (urlOrigem == null || !urlOrigem.startsWith(publicUrlBase + "/")) return null;
        String keyOrigem = urlOrigem.substring(publicUrlBase.length() + 1);
        try {
            s3Client.copyObject(CopyObjectRequest.builder()
                    .sourceBucket(bucketName).sourceKey(keyOrigem)
                    .destinationBucket(bucketName).destinationKey(keyDestino)
                    .build());
            return publicUrlBase + "/" + keyDestino;
        } catch (Exception e) {
            log.warn("Falha ao copiar objeto no R2 (origem={}): {}", keyOrigem, e.getMessage());
            return null;
        }
    }
}
