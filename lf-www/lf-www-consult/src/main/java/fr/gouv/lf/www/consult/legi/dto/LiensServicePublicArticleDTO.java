package fr.gouv.lf.www.consult.legi.dto;

import fr.gouv.lf.commons.impl.model.chrono.dto.LienServicePublicDTO;

import java.util.ArrayList;
import java.util.List;

public class LiensServicePublicArticleDTO {

    private String id;
    private String cid;
    List<LienServicePublicDTO> liensSP = new ArrayList<>();

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getCid() { return cid; }

    public void setCid(String cid) { this.cid = cid; }

    public List<LienServicePublicDTO> getLiensSP() { return liensSP; }

    public void setLiensSP(List<LienServicePublicDTO> liensSP) { this.liensSP = liensSP; }
}
