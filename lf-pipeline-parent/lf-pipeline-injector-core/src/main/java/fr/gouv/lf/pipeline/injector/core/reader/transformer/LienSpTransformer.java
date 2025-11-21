package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import fr.gouv.lf.commons.impl.model.liensp.FicheSp;
import fr.gouv.lf.commons.impl.model.liensp.LienSp;
import fr.gouv.lf.commons.impl.model.liensp.dto.FicheSpDTO;
import fr.gouv.lf.commons.impl.model.liensp.dto.LienSpDTO;

public class LienSpTransformer {

    private LienSpTransformer() {
        //NOP
    }

    private static class LienSpTransformerHolder {
        private LienSpTransformerHolder() {
            // NOP
        }
        private static final LienSpTransformer instance = new LienSpTransformer();
    }

    public static LienSpTransformer getInstance() {
        return LienSpTransformer.LienSpTransformerHolder.instance;
    }

    public FicheSp transform(FicheSpDTO dto) {

        FicheSp ficheSp = new FicheSp();

        for (LienSpDTO lienDto : dto.getLiensSpList()) {

            LienSp lienSp = new LienSp();

            lienSp.setId(lienDto.getId());
            lienSp.setCid(lienDto.getCid());
            lienSp.setNomFiche(dto.getNomFiche());
            lienSp.setSpTitre(dto.getSpTitre());
            lienSp.setTypeFiche(dto.getTypeFiche());
            lienSp.setDcDate(dto.getDcDate());
            lienSp.setSpUrl(dto.getSpUrl());

            ficheSp.getLienSpList().add(lienSp);

        }
        return ficheSp;
    }


}
