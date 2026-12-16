package net.kira.fantasymap.model.mapgrid

import net.kira.fantasymap.model.resourses.Resource
import net.kira.fantasymap.model.pointshape.Lake
import net.kira.fantasymap.model.pointshape.PointShape
import net.kira.fantasymap.model.pointshape.River
import net.kira.fantasymap.model.society.Culture
import net.kira.fantasymap.model.society.Religion
import net.kira.fantasymap.model.society.race.Race
import java.util.concurrent.CopyOnWriteArrayList

class MapGrid {
    val vertices = ArrayList<Vertex>()
    val edges = ArrayList<Edge>()
    val cells = ArrayList<Cell>()
    val lakes = CopyOnWriteArrayList<Lake>()      // плитки рисуются в фоновых потоках, а правки идут из основного
    val rivers = CopyOnWriteArrayList<River>()
    var maxPopulationDensity = 0f
    var merkatorProjection = false

    private val allVertices = ArrayList<Vertex>()          // все когда-либо созданные вершины, индекс = id (удалённые остаются)
    private val shapes = HashMap<Int, PointShape>()        // все когда-либо добавленные озёра и реки, включая удалённые
    private var nextShapeId = 0
    var races: List<Race> = emptyList()
    var cultures: List<Culture> = emptyList()
    var religions: List<Religion> = emptyList()
    var resources: List<Resource> = emptyList()

    fun addVertex(x: Float, y: Float): Vertex =
        Vertex(allVertices.size, x, y).also {
            vertices.add(it)
            allVertices.add(it)
        }

    fun vertexById(id: Int): Vertex = allVertices[id]

    // Ребро между двумя вершинами по их id.
    fun findEdge(startId: Int, endId: Int): Edge? {
        val a = vertexById(startId)
        return a.edges.firstOrNull { it.otherVertex(a).id == endId }
    }
    private val seam = HashMap<Cell, ArrayList<Cell>>()      // клетка у края -> клетки у противоположного края

    // Клетки у правого и левого края, чьи диапазоны по Y пересекаются, считаем соседями.
    var wrapWidth = 0f      // 0: карта не замкнута

    fun linkSeam(width: Float, band: Float) {
        wrapWidth = width
        seam.clear()
        val left = cells.filter { it.getCenter().first < band }
        val right = cells.filter { it.getCenter().first > width - band }
        for (a in right) for (b in left) {
            if (a.minY < b.maxY && b.minY < a.maxY) {
                seam.getOrPut(a) { ArrayList() }.add(b)
                seam.getOrPut(b) { ArrayList() }.add(a)
            }
        }
    }

    // Соседи по рёбрам плюс соседи через шов.
    fun neighbors(cell: Cell): List<Cell> {
        val result = ArrayList<Cell>(cell.edges.size + 2)
        for (edge in cell.edges) edge.otherCell(cell)?.let { if (!it.isRemoved) result.add(it) }
        seam[cell]?.let { list -> for (other in list) if (!other.isRemoved) result.add(other) }
        return result
    }

    fun addLake(lake: Lake) {
        register(lake)
        lakes.add(lake)
    }

    fun addRiver(river: River) {
        register(river)
        rivers.add(river)
    }

    fun shapeById(id: Int): PointShape = shapes.getValue(id)

    private fun register(shape: PointShape) {
        if (shape.id < 0) shape.id = nextShapeId
        nextShapeId = maxOf(nextShapeId, shape.id + 1)      // при загрузке id приходит из файла
        shapes[shape.id] = shape
    }

    // Вершины клетки по кругу, в любом направлении. Общие рёбра с соседями находятся автоматически.
    fun addCell(corners: List<Vertex>): Cell {
        require(corners.size >= 3) { "A cell needs at least 3 corners" }
        val cell = Cell(cells.size)
        for (i in corners.indices) {
            val a = corners[i]
            val b = corners[(i + 1) % corners.size]
            cell.edges.add(findOrCreateEdge(a, b, cell))
        }
        cell.updateBounds()
        cells.add(cell)
        return cell
    }

    private fun findOrCreateEdge(a: Vertex, b: Vertex, cell: Cell): Edge {
        val existing = a.edges.firstOrNull { it.otherVertex(a) === b }
        if (existing != null) {
            existing.attachCell(cell)
            return existing
        }
        val edge = Edge(a, b, cell)
        a.edges.add(edge)
        b.edges.add(edge)
        edges.add(edge)
        return edge
    }
}