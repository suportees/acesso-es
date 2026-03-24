package br.ufrn.imd.acesso.services;

import br.ufrn.imd.imdevframe.file.client.FileClient;
import br.ufrn.imd.imdevframe.file.dtos.ArquivoDto;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * IMPLEMENTACAO PADRAO DE UM CACHE PARA O SERVICO DE ARQUIVOS
 *
 * Estamos trocando uma chamada local de leitura de arquivos por uma chamada remota, por isso é essencial diminuir
 * o número de chamadas ao serviço de arquivos sempre que possível.
 * Principalmente quando existe um sistema onde por exemplo, a cada chamada de um página são listadas várias
 * imagens. Isso gerará várias chamadas à base de arquivos a cada usuário que acessar o sistema.
 * O que pode onerar a execução. O jerimum jobs faz isso para as imagens das empresas.
 *
 * Uma solução é manter um cache local desses arquivos, para a cada acesso à página não gerar chamadas ao serviço remoto.
 * SEMPRE USE CACHE QUANDO POSSÍVEL.
 *
 * Uma possível implementação é usando o Caffeine cache.
 *
 * @author jadson santos - jadson.santos@ufrn.br
 */
@Service
public class FileServiceCache {

    public static final int MAXIMUM_CACHE_SIZE = 200; // Pior caso vai usar 600MB, porque cada imagem tem no máximo 3MB
    public static final int CACHE_EXPIRATION_HOURS = 48;

    @Autowired
    FileClient fileClient;


    private final Cache<String, ArquivoDto> CACHE;

    private FileServiceCache() {
        CACHE = Caffeine.newBuilder()
                .maximumSize(MAXIMUM_CACHE_SIZE)
                .expireAfterWrite(CACHE_EXPIRATION_HOURS, TimeUnit.HOURS)
                .build();
    }


    ///  get

    public boolean isFileInCache(String uuid) {return CACHE.getIfPresent(uuid) != null;}

    public ArquivoDto getFile(String uuid) {
        return getFromCache(uuid, false);
    }

    public ArquivoDto getFileWithContent(String uuid) {return getFromCache(uuid, true);}


    ///  update

    public void updateFile(String uuid) { if ( isFileInCache(uuid) ) fetchAndCache(uuid, false);}

    public void updateFileWithContent(String uuid) { if ( isFileInCache(uuid) ) fetchAndCache(uuid, true);}

    ///  evct

    public void evictArquivo(String uuid) {CACHE.invalidate(uuid);}


    ///////////////////////////////////////////////////////


    private ArquivoDto getFromCache(String uuid, boolean fetchContent) {
        ArquivoDto dto = CACHE.getIfPresent(uuid);
        if (dto != null)
            return dto;
        return fetchAndCache(uuid, fetchContent);
    }

    private ArquivoDto fetchAndCache(String uuid, boolean fetchContent) {
        ArquivoDto dto = fileClient.getMetaData(uuid);
        if (fetchContent) {
            dto.bytes = fileClient.getContent(uuid);
        }
        CACHE.put(uuid, dto);
        return dto;
    }


}
