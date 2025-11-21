package fr.gouv.lf.pipeline.nifi.injector.processor.model;

import java.lang.reflect.Type;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import fr.gouv.lf.commons.impl.model.structure.StructureLien;

public class LienAdapter implements JsonSerializer<StructureLien>, JsonDeserializer<StructureLien> {

  @Override
  public StructureLien deserialize(JsonElement json, Type typeOfT,
        JsonDeserializationContext context) throws JsonParseException {
      JsonObject jsonObject = json.getAsJsonObject();
      String type = jsonObject.get("type").getAsString();
      JsonElement element = jsonObject.get("properties");
      try {
        return context.deserialize(element,
              Class.forName("fr.gouv.lf.commons.impl.model.structure." + type));
      } catch (ClassNotFoundException cnfe) {
        throw new JsonParseException("Unknown element type: " + type, cnfe);
      }
  }

  @Override
  public JsonElement serialize(StructureLien src, Type typeOfSrc,
        JsonSerializationContext context) {
      JsonObject result = new JsonObject();

      result.add("type", new JsonPrimitive(src.getClass().getSimpleName()));
      result.add("properties", context.serialize(src, src.getClass()));
      return result;

  }

}
