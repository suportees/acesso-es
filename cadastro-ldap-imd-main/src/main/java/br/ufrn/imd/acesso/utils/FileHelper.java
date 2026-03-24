package br.ufrn.imd.acesso.utils;

import br.ufrn.imd.acesso.services.FileServiceCache;
import br.ufrn.imd.imdevframe.file.client.FileClient;
import br.ufrn.imd.imdevframe.file.dtos.ArquivoDto;
import br.ufrn.imd.imdevframe.file.exceptions.FileClientException;
import br.ufrn.imd.imdevframe.helper.UsuarioHelper;
import br.ufrn.imd.imdevframe.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class FileHelper {

    @Autowired
    private FileClient fileClient;

    @Autowired
    private UsuarioHelper usuarioHelper;

    @Autowired
    private FileServiceCache fileServiceCache;

    public String createFile(MultipartFile file) throws IOException {
        String uuid_file;

        // Obtém o usuário logado
        Usuario loggedUser = usuarioHelper.getUsuarioLogado();

        try {
            // Se houver usuário logado, define o ID no fileClient
            if (loggedUser != null){
                // Configura o usuário logado para o client de arquivos
                fileClient.setLoggedInUserId(loggedUser.getId());
            } else {
                fileClient.setLoggedInUserId(0L); // Se o usuário for nulo, usa 0L como identificador de sistema/anônimo
            }

            // Cria o arquivo no sistema e obtém o UUID
            uuid_file = fileClient.createFile(
                    file.getInputStream(), // Conteúdo do arquivo
                    file.getOriginalFilename() // Nome do arquivo
            ).getUuid();

        } catch (IOException e) {
            // Lança uma exceção em caso de erro
            throw new IOException(e);
        }

        return uuid_file;
    }

    public String updateFile(MultipartFile file, String uuidMidia) throws IOException {
        ArquivoDto midia;

        // Obtém o usuário logado
        Usuario loggedUser = usuarioHelper.getUsuarioLogado();

        try {
            // Configura o usuário logado no client de arquivos
            fileClient.setLoggedInUserId(loggedUser.getId());

            // Atualiza o arquivo no sistema e obtém o novo UUID
            midia = fileClient.updateFile(
                    uuidMidia, // UUID do arquivo existente a ser atualizado
                    file.getInputStream(), // Novo conteúdo do arquivo
                    file.getOriginalFilename() // Nome do arquivo
            );

            // Atualiza o cache do serviço de arquivos
            fileServiceCache.updateFileWithContent(midia.getUuid());

        } catch (IOException e) {
            // Lança uma exceção caso ocorra um erro durante o processo
            throw new IOException("Erro ao atualizar o arquivo: " + e.getMessage(), e);
        }

        return midia.getUuid(); // Retorna o UUID do arquivo atualizado
    }

    public void deleteFile(String uuidMidia) throws IOException {
        // Obtém o usuário logado
        Usuario loggedUser = usuarioHelper.getUsuarioLogado();

        try {
            if (isFileExists(uuidMidia)){
                // Configura o usuário logado para o client de arquivos
                fileClient.setLoggedInUserId(loggedUser.getId());

                // Deleta o arquivo e obtém o UUID do arquivo excluído
                fileClient.deleteFile(uuidMidia).getUuid();
            }
        } catch (Exception e) {
            // Lança exceção caso ocorra erro ao deletar o arquivo
            throw new IOException(e);
        }
    }

    public ArquivoDto searchFile(String uuid) {
        // Retorna null se o UUID for nulo, vazio ou o arquivo não existir
        if (uuid == null || uuid.isEmpty() || !isFileExists(uuid)) {
            return null; // Retorna null caso o UUID seja inválido
        }

        try {
            // Tenta buscar os dados do arquivo com o UUID fornecido
            return fileServiceCache.getFileWithContent(uuid);
        } catch (FileClientException e) {
            // Caso ocorra uma exceção, retorna null
            return null;
        }
    }

    public Boolean isFileExists(String uuid) {

        // Retorna falso se o UUID for nulo ou vazio
        if (uuid == null || uuid.isEmpty()) {
            return false;
        }

        try {
            // Se o uuid for válido, tenta buscar o arquivo
            if (fileServiceCache.getFileWithContent(uuid) != null) {
                return true; // Arquivo válido
            }

            return false; // Arquivo não encontrado
        } catch (FileClientException e) {
            // Caso uma exceção FileClientException ocorra, o arquivo não é válido
            return false;
        }
    }

    public void downloadFile(String hash, HttpServletResponse response) throws IOException {
        // Obtém os metadados do arquivo, incluindo o UUID
        ArquivoDto arquivoDto = fileServiceCache.getFileWithContent(hash);

        // Obtenha o conteúdo do arquivo em base64
        byte[] fileContent = arquivoDto.getBytes();

        // Configura o cabeçalho da resposta para indicar o tipo de arquivo e forçar o download
        response.setContentType(String.valueOf(fileClient.getMediaType(arquivoDto.getNome())));

        // Aqui foi alterado de
        response.setHeader("Content-Disposition", "attachment; filename=" + arquivoDto.getNome().replace(" ", "_"));

        // Escreve o conteúdo do arquivo na resposta
        try (ServletOutputStream out = response.getOutputStream()) {
            out.write(fileContent);
            out.flush();
        } catch (IOException e) {
            // Lança uma exceção com uma mensagem específica em caso de erro ao escrever o arquivo
            throw new IOException("Erro ao escrever o arquivo para o download.", e);
        }
    }
}

