package fr.gouv.lf.engine.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.codec.binary.Base64InputStream;

public class DecodeUtil {
    private DecodeUtil() {
    }

    private static class DecodeUtilHolder {
        private static final DecodeUtil INSTANCE = new DecodeUtil();

        private DecodeUtilHolder() {
        }
    }

    public static DecodeUtil getInstance() {
        return DecodeUtilHolder.INSTANCE;
    }

    /**
     * Récupère l'offset de démarrage d'un pdf signé
     *
     * @param file            Fichier à lire
     * @param decodeSignature Fonction de lecture du fichier décodé
     * @throws IOException
     */
    public void seekToFileStart(FileInputStream fis) throws IOException {

        String tagBegin = "<xjo:Donnee>";
        StringBuilder content = new StringBuilder();
        int buffer;

        // Lecture du stream jusqu'à la balise de début
        while ((buffer = fis.read()) > 0) {

            content.append((char) buffer);

            if (content.length() > tagBegin.length()) {
                content.deleteCharAt(0);
            }

            if (content.indexOf(tagBegin) != -1) {
                // On a lu jusqu'à la balise de début, le reste est à décoder en base 64
                return;
            }
        }
    }

}
