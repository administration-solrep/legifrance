package fr.gouv.lf.www.consult.jorf.utils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import fr.gouv.lf.commons.core.search.dto.FileDTO;

public class DisplayJorfUtilsTest {

  @Test
  public void testGetJosPatPDFFileOrderedByType() {
      Map<DisplayOrderedJoTypeEnum, List<FileDTO>> result =
            DisplayJorfUtils.getJosPatPDFFileOrderedByType(getUnorderedPDFFiles());
      DisplayOrderedJoTypeEnum[] actual = result.keySet().toArray(
            new DisplayOrderedJoTypeEnum[result.keySet().size()]);
      DisplayOrderedJoTypeEnum[] expected = new DisplayOrderedJoTypeEnum[] {
            DisplayOrderedJoTypeEnum.JORF,
            DisplayOrderedJoTypeEnum.JOEF,
            DisplayOrderedJoTypeEnum.JODEF,
            DisplayOrderedJoTypeEnum.BOFFL,
            DisplayOrderedJoTypeEnum.JOFL,
            DisplayOrderedJoTypeEnum.JOFC,
            DisplayOrderedJoTypeEnum.JOHCFA,
            DisplayOrderedJoTypeEnum.JORFA,
            DisplayOrderedJoTypeEnum.UNKNOWN
      };
      assertArrayEquals(expected, actual);
      expected[0] = DisplayOrderedJoTypeEnum.JOEF;
      expected[1] = DisplayOrderedJoTypeEnum.JORF;
      assertThatThrownBy(
            () -> assertArrayEquals(expected, actual)).isInstanceOf(AssertionError.class);
      List<DisplayOrderedJoTypeEnum> expectedOrderInJorf = getOrderedJorfFiles();
      List<DisplayOrderedJoTypeEnum> actualOrderInJorf = new LinkedList<>();
      result.get(DisplayOrderedJoTypeEnum.JORF).forEach(file -> {
        actualOrderInJorf.add(DisplayOrderedJoTypeEnum.valueOf(file.getType()));
      });
      assertEquals(expectedOrderInJorf, actualOrderInJorf);
      Collections.rotate(expectedOrderInJorf.subList(0, expectedOrderInJorf.size()), -1);
      assertNotEquals(expectedOrderInJorf, actualOrderInJorf);
  }

  private List<FileDTO> getUnorderedPDFFiles() {
      List<FileDTO> filesDTO = new LinkedList<>();
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JORF_NC));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.UNKNOWN));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JOP));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JORFA));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JOFC));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JOHCFA));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.BOFFL));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JODEF));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JOEF));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JOFL));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JORF));
      filesDTO.add(getFileDTO(DisplayOrderedJoTypeEnum.JORF_NA));
      return filesDTO;
  }

  private List<DisplayOrderedJoTypeEnum> getOrderedJorfFiles() {
      List<DisplayOrderedJoTypeEnum> jorfTypeOrder = new LinkedList<>();
      jorfTypeOrder.add(DisplayOrderedJoTypeEnum.JORF);
      jorfTypeOrder.add(DisplayOrderedJoTypeEnum.JOP);
      jorfTypeOrder.add(DisplayOrderedJoTypeEnum.JORF_NC);
      jorfTypeOrder.add(DisplayOrderedJoTypeEnum.JORF_NA);
      return jorfTypeOrder ;
  }

  private FileDTO getFileDTO(DisplayOrderedJoTypeEnum type) {
      FileDTO fileDTO = new FileDTO();
      fileDTO.setType(type.toString());
      return fileDTO;
  }

}
