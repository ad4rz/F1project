package com.example.f1project.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter

// Gson przypisuje pola bez wywołania konstruktora klasy danych Kotlina.
interface ApiDto

@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiredField

internal fun apiGson(): Gson = GsonBuilder().registerTypeAdapterFactory(ApiAdapterFactory).create()

private object ApiAdapterFactory : TypeAdapterFactory {
    override fun <T> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T>? {
        val model = ApiDto::class.java.isAssignableFrom(type.rawType)
        val list = List::class.java.isAssignableFrom(type.rawType)
        if (!model && !list) return null
        val delegate = gson.getDelegateAdapter(this, type)
        val tree = gson.getAdapter(JsonElement::class.java)
        val required = type.rawType.declaredFields.filter { it.isAnnotationPresent(RequiredField::class.java) }
            .map { it.getAnnotation(SerializedName::class.java)?.value ?: it.name }
        return object : TypeAdapter<T>() {
            override fun write(out: JsonWriter, value: T) = delegate.write(out, value)

            override fun read(input: JsonReader): T {
                if (input.peek() == JsonToken.NULL) return delegate.read(input)
                if (list) {
                    val result = delegate.read(input)
                    if ((result as List<*>).any { it == null }) throw JsonParseException("Null in $type")
                    return result
                }
                val value = tree.read(input)
                if (!value.isJsonObject) throw JsonParseException("Expected object: $type")
                val obj = value.asJsonObject
                for (name in required) {
                    if (!obj.has(name) || obj[name].isJsonNull) throw JsonParseException("Missing $type.$name")
                }
                return delegate.fromJsonTree(value)
            }
        }
    }
}
