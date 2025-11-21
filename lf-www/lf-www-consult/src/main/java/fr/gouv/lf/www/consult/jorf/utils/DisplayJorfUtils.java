package fr.gouv.lf.www.consult.jorf.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.EnumUtils;

import fr.gouv.lf.commons.core.search.dto.FileDTO;

public final class DisplayJorfUtils {

  private DisplayJorfUtils() { }

  public static Map<DisplayOrderedJoTypeEnum, List<FileDTO>> getJosPatPDFFileOrderedByType(
        List<FileDTO> unorderedJosPatPDFFiles
  ) {
      Map<DisplayOrderedJoTypeEnum, List<FileDTO>> orderedJosPatPDFFiles =
            new EnumMap<>(DisplayOrderedJoTypeEnum.class);
      unorderedJosPatPDFFiles.forEach(file -> computeFileDTOToMap(file, orderedJosPatPDFFiles));
      orderedJosPatPDFFiles.forEach((key, values) -> values.sort(jorfFileDTOComparator()));
      return orderedJosPatPDFFiles;
  }

  public static DisplayOrderedJoTypeEnum getJoTypeEnumFromString(String joTypeString) {
      DisplayOrderedJoTypeEnum joType = DisplayOrderedJoTypeEnum.UNKNOWN;
      if(EnumUtils.isValidEnum(DisplayOrderedJoTypeEnum.class, joTypeString)) {
        joType = DisplayOrderedJoTypeEnum.valueOf(joTypeString);
      }
      return joType;
  }

  public static Comparator<FileDTO> jorfFileDTOComparator() {
      return (o1, o2) -> {
            DisplayOrderedJoTypeEnum o1Type = getJoTypeEnumFromString(o1.getType());
            DisplayOrderedJoTypeEnum o2Type = getJoTypeEnumFromString(o2.getType());
            int compareTypesResult = o1Type.compareTo(o2Type);
            if(compareTypesResult != 0) {
              return compareTypesResult;
            }
            return o1.getFileName().compareTo(o2.getFileName());
      };
  }

  private static void computeFileDTOToMap(
        FileDTO file,
        Map<DisplayOrderedJoTypeEnum, List<FileDTO>> joMap
  ) {
      DisplayOrderedJoTypeEnum joRegroupement =
            DisplayOrderedJoTypeEnum.getJoRegroupementFromJoType(
                  getJoTypeEnumFromString(file.getType()));
      if(! joMap.containsKey(joRegroupement)) {
        joMap.put(joRegroupement, new ArrayList<>());
      }
      joMap.get(joRegroupement).add(file);
  }

}
