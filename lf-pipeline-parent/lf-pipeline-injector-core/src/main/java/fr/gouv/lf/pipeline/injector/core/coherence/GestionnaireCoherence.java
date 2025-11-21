package fr.gouv.lf.pipeline.injector.core.coherence;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.pipeline.injector.model.coherence.DetailAnomalieVerification;

public class GestionnaireCoherence {
  private List<DetailAnomalieVerification> anomalies = new ArrayList<>();

  public void ajouteAnomalie(DetailAnomalieVerification detailAnomalie) {
      this.anomalies.add(detailAnomalie);
  }

  public List<DetailAnomalieVerification> getAnomalies() {
      return anomalies;
  }
}
