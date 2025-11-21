package fr.gouv.lf.www.list.factory.bodmr;

import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.www.utils.CryptUtils;
import org.apache.commons.lang3.StringUtils;

public class BodmrFactory {


    public static FileDTO buildData(PdfMetadata fileMeta, boolean securedByCaptcha) {

        if (StringUtils.isNotBlank(fileMeta.getId())) {
            FileDTO dto = new FileDTO();
            dto.setDisplaySize(fileMeta.getDisplaySize());
            dto.setFileName(fileMeta.getFileName());
            if (securedByCaptcha) {
                dto.setId(CryptUtils.encrypt(fileMeta.getId()));
            } else {
                dto.setId(CryptUtils.encryptSimple(fileMeta.getId()));
            }

            dto.setDatePubli(fileMeta.getDatePubli());
            dto.setOrigine("BODMR");
            dto.setSecuredByCaptcha(securedByCaptcha);
          /* dto.setTitle(JorfFileTitleMapper.getLabel(fileMeta.getType(), fileMeta.getDatePubli(),
                    fileMeta.getFileName()));*/
            dto.setType(fileMeta.getType());
            dto.setNum(fileMeta.getNum());
        /*    dto.setSummaryTitle(JorfFileTitleMapper.getSummaryTitle(dto.getType(), dto.getNum(),
                    dto.getDatePubli()));*/

            return dto;
        }
        return null;
    }
}
