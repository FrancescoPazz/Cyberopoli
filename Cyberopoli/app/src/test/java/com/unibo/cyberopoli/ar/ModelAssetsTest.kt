package com.unibo.cyberopoli.ar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import com.unibo.cyberopoli.data.models.game.PERIMETER_CELLS
import com.unibo.cyberopoli.ui.screens.ar.view.composables.BOARD_MODEL
import com.unibo.cyberopoli.ui.screens.ar.view.composables.BOARD_TILE_TOP
import com.unibo.cyberopoli.util.PlayerColorUtils
import com.unibo.cyberopoli.util.cellCenter
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val KB = 1024L
private const val ERROR = 0.001f

/** The 3D models written by the scripts in design/blender must match what the app expects of them. */
class ModelAssetsTest {
    private val looks = listOf("a", "b", "c", "d", "e").let { ids -> ids.map { PlayerColorUtils.lookFor(it, ids) } }
    private val pawns = looks.map { it.model }

    @Test
    fun theAppShipsOnlyTheModelsItReads() {
        assertEquals(
            (pawns + BOARD_MODEL).toSet(),
            File(ASSETS, "models")
                .walk()
                .filter { it.isFile }
                .map { "models/${it.name}" }
                .toSet(),
        )
    }

    @Test
    fun modelsHaveNoTransformsAndNoImages() {
        (pawns + BOARD_MODEL).map { Glb(it) }.forEach { model ->
            assertTrue(model.name, model.nodes.all { node -> listOf("translation", "rotation", "scale", "matrix").none { it in node } })
            assertTrue(model.name, "images" !in model.json)
        }
    }

    @Test
    fun pawnsAreLightAndStandOnTheirOrigin() {
        pawns.map { Glb(it) }.forEach { pawn ->
            assertTrue(pawn.name, pawn.size <= 300 * KB)
            assertEquals(pawn.name, 1, pawn.json.array("meshes").size)
            assertTrue(pawn.name, pawn.triangles <= 5_000)
            val bounds = pawn.bounds()
            listOf(-0.3f, 0f, -0.3f).forEachIndexed { axis, value -> assertEquals(pawn.name, value, bounds.min[axis], ERROR) }
            listOf(0.3f, 1f, 0.3f).forEachIndexed { axis, value -> assertEquals(pawn.name, value, bounds.max[axis], ERROR) }
        }
    }

    @Test
    fun pawnsHaveTheColourOfTheirPlayerAndALightAtTheBase() {
        looks.forEach { look ->
            val materials = Glb(look.model).json.array("materials").associateBy { it.text("name") }
            val plastic = materials.getValue("plastic")
            val base = plastic.getValue("pbrMetallicRoughness").jsonObject.floats("baseColorFactor")
            linear(look.color).forEachIndexed { i, channel -> assertEquals(look.model, channel, base[i], 0.002f) }
            assertTrue(look.model, materials.getValue("neon").floats("emissiveFactor").any { it > 0f })
        }
    }

    // SceneView scales the board on its longest side: if it is not seven units, the cells are not where the pawns go.
    @Test
    fun theBoardIsSevenUnitsWideAndStandsOnItsOrigin() {
        val board = Glb(BOARD_MODEL)
        assertTrue(board.size <= 1_500 * KB)
        val bounds = board.bounds()
        listOf(-3.5f, 0f, -3.5f).forEachIndexed { axis, value -> assertEquals(value, bounds.min[axis], ERROR) }
        assertEquals(3.5f, bounds.max[0], ERROR)
        assertEquals(3.5f, bounds.max[2], ERROR)
        assertTrue(bounds.max[1] <= 7f)
    }

    @Test
    fun theCellsOfTheBoardAreThoseOfTheGame() {
        val cells = Glb(BOARD_MODEL).nodes.map { it.text("name") }.filter { it.startsWith("cell_") }
        assertEquals(PERIMETER_CELLS.map { (index, cell) -> "cell_${index}_${cell.type}" }.toSet(), cells.toSet())
    }

    @Test
    fun theCellsOfTheBoardAreWhereThePawnsGo() {
        val board = Glb(BOARD_MODEL)
        PERIMETER_CELLS.forEach { (index, cell) ->
            val tile = board.bounds(node = "cell_${index}_${cell.type}", material = "tile")
            val (x, z) = cellCenter(index)
            assertEquals("cell $index", x, (tile.min[0] + tile.max[0]) / 2, ERROR)
            assertEquals("cell $index", z, (tile.min[2] + tile.max[2]) / 2, ERROR)
            assertEquals("cell $index", BOARD_TILE_TOP, tile.max[1], ERROR)
        }
    }

    private fun linear(color: Color): List<Float> = color.convert(ColorSpaces.LinearSrgb).let { listOf(it.red, it.green, it.blue) }
}

private const val ASSETS = "src/main/assets"

private class Bounds(
    val min: List<Float>,
    val max: List<Float>,
)

/** What is written in the JSON part of a binary glTF file. */
private class Glb(
    val name: String,
) {
    private val file = File(ASSETS, name)
    val size = file.length()
    val json: JsonObject = header()
    val nodes = json.array("nodes")

    private val primitives
        get() = nodes.flatMap { primitivesOf(it) }

    val triangles
        get() = primitives.sumOf { accessor(it.int("indices")).int("count") } / 3

    fun bounds(
        node: String? = null,
        material: String? = null,
    ): Bounds {
        val parts =
            nodes
                .filter { node == null || it.text("name") == node }
                .flatMap { primitivesOf(it) }
                .filter { material == null || json.array("materials")[it.int("material")].text("name") == material }
                .map { accessor(it.getValue("attributes").jsonObject.int("POSITION")) }
        val min = List(3) { axis -> parts.minOf { it.floats("min")[axis] } }
        val max = List(3) { axis -> parts.maxOf { it.floats("max")[axis] } }
        return Bounds(min, max)
    }

    private fun primitivesOf(node: JsonObject): List<JsonObject> {
        val mesh = node["mesh"] ?: return emptyList()
        return json.array("meshes")[mesh.jsonPrimitive.int].array("primitives")
    }

    private fun accessor(index: Int) = json.array("accessors")[index]

    // The file starts with twelve bytes of header, then the length and the kind of the JSON part.
    private fun header(): JsonObject {
        val bytes = file.readBytes()
        val length = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt(12)
        return Json.parseToJsonElement(bytes.decodeToString(20, 20 + length)).jsonObject
    }
}

private fun JsonObject.array(key: String) = (get(key) ?: JsonArray(emptyList())).jsonArray.map { it.jsonObject }

private fun JsonObject.floats(key: String) = get(key)?.jsonArray?.map { it.jsonPrimitive.float }.orEmpty()

private fun JsonObject.int(key: String) = getValue(key).jsonPrimitive.int

private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content
