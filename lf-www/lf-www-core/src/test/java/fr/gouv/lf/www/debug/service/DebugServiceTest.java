package fr.gouv.lf.www.debug.service;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.engine.api.model.response.ElasticData;
import fr.gouv.lf.www.debug.dto.ElasticInfoDTO;
import fr.gouv.lf.www.debug.repository.DebugInfoRepository;
import fr.gouv.lf.www.debug.repository.DebugInfoRepositoryImpl;

public class DebugServiceTest {

  private DebugInfoRepository mockRepo = Mockito.mock(DebugInfoRepositoryImpl.class);
  private DebugInfoServiceImpl service = new DebugInfoServiceImpl();

  @Test
  public void testWhenTheresNoData() {
      service.debugInfoRepository = mockRepo;
      Mockito.when(mockRepo.getElasticStatInfo()).thenReturn(null);

      Assert.assertNull(service.getElasticStatInfo());

  }

  @Test
  public void testWithData() {
      service.debugInfoRepository = mockRepo;
      Mockito.when(mockRepo.getElasticStatInfo()).thenReturn(buildMockElasticStatsInfo());

      List<ElasticInfoDTO> lstInfos = service.getElasticStatInfo();
      Assert.assertNotNull(lstInfos);
      Assert.assertEquals(2, lstInfos.size());
      Assert.assertEquals("01/01/2018 00:00", lstInfos.get(0).transformLastIndexDate());
      Assert.assertEquals("data_legi", lstInfos.get(0).getIndexName());
      Assert.assertEquals(12, lstInfos.get(0).getNbDoc());
      Assert.assertEquals("blabla", lstInfos.get(0).getUsage());

      Assert.assertEquals("Pas d'information", lstInfos.get(1).transformLastIndexDate());
      Assert.assertEquals("data_jorf_cont", lstInfos.get(1).getIndexName());
      Assert.assertEquals(12, lstInfos.get(1).getNbDoc());
      Assert.assertEquals("blabla", lstInfos.get(1).getUsage());

  }

  private List<ElasticData> buildMockElasticStatsInfo() {
      ElasticData data1 = new ElasticData();
      ElasticData data2 = new ElasticData();

      data1.setIndexName("data_legi");
      data1.setLastIndex(LegifranceDateUtils.asDate("01/01/2018", "dd/MM/yyyy"));
      data1.setNbDoc(12);
      data1.setUsage("blabla");

      data2.setIndexName("data_jorf_cont");
      data2.setNbDoc(12);
      data2.setUsage("blabla");

      return Lists.newArrayList(data1, data2);
  }

}
