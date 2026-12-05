package cl.rinconsur.usuarios.service;

import cl.rinconsur.usuarios.exception.RecursoNoEncontradoException;
import cl.rinconsur.usuarios.exception.ReglaNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

// Esta clase guarda las fotos como archivos en una carpeta del servidor.
// En la base de datos solo queda el nombre del archivo (la url), no la imagen completa.
@Service
public class AlmacenamientoService {

    private final Path carpeta;

    public AlmacenamientoService(@Value("${app.avatares.carpeta}") String carpeta) {
        // lo paso a ruta absoluta para que no dependa de desde donde se inicie el servicio
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
        try {
            // si la carpeta no existe la creo yo, asi no hay que hacerla a mano
            Files.createDirectories(this.carpeta);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear la carpeta de avatares: " + this.carpeta, e);
        }
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("No se recibió ninguna imagen");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new ReglaNegocioException("El archivo debe ser una imagen");
        }

        // nombre aleatorio para que dos usuarios nunca pisen la foto del otro
        String nombre = UUID.randomUUID() + ".jpg";
        try {
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen en el servidor");
        }
        return nombre;
    }

    public byte[] leer(String nombre) {
        try {
            return Files.readAllBytes(resolver(nombre));
        } catch (IOException e) {
            throw new RecursoNoEncontradoException("La imagen no existe en el servidor");
        }
    }

    public void eliminar(String nombre) {
        if (nombre == null) {
            return;
        }
        try {
            Files.deleteIfExists(resolver(nombre));
        } catch (IOException ignorada) {
            // si no se puede borrar no es grave, solo queda un archivo de mas
        }
    }

    // me aseguro de que el nombre no pueda salirse de la carpeta (por ejemplo con ../)
    private Path resolver(String nombre) {
        Path archivo = carpeta.resolve(nombre).normalize();
        if (!archivo.startsWith(carpeta)) {
            throw new RecursoNoEncontradoException("La imagen no existe en el servidor");
        }
        return archivo;
    }
}
