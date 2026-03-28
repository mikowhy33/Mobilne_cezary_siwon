package pl.wsei.pam.lab03.ui

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import pl.wsei.pam.lab01.R
import java.util.Stack
import java.util.Timer`
import kotlin.concurrent.schedule`

class Lab03Activity : AppCompatActivity() {

    private lateinit var mBoard: GridLayout
    private lateinit var mBoardModel: MemoryBoardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab03)

        val size = intent.getIntArrayExtra("size") ?: intArrayOf(3, 3)
        val rows = size[0]
        val cols = size[1]

        Toast.makeText(this, "Generuję planszę: $rows x $cols", Toast.LENGTH_SHORT).show()

        mBoard = findViewById(R.id.memory_board)
        mBoard.columnCount = cols
        mBoard.rowCount = rows

        // ZMIANA 1: Zapisywanie/odczytywanie stanu z instrukcji
        if (savedInstanceState != null) {
            val savedState = savedInstanceState.getIntArray("game_state")
            mBoardModel = MemoryBoardView(mBoard, cols, rows)
            if (savedState != null) {
                mBoardModel.setState(savedState)
            }
        } else {
            // Pierwsze uruchomienie
            mBoardModel = MemoryBoardView(mBoard, cols, rows)
        }

        mBoardModel.setOnGameChangeListener { e ->
            when (e.state) {
                GameStates.Matching -> {
                    e.tiles.forEach { it.revealed = true }
                }
                GameStates.Match -> {
                    e.tiles.forEach { it.revealed = true }
                }
                GameStates.NoMatch -> {
                    e.tiles.forEach { it.revealed = true }
                    Timer().schedule(2000) {
                        runOnUiThread {
                            e.tiles.forEach { it.revealed = false }
                        }
                    }
                }
                GameStates.Finished -> {
                    e.tiles.forEach { it.revealed = true }
                    Toast.makeText(this, "Game finished", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ZMIANA 2: Metoda zapisująca stan przy obrocie ekranu
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray("game_state", mBoardModel.getState())
    }
}

// =====================================================================
// KLASY LOGIKI
// =====================================================================

data class Tile(val button: ImageButton, val tileResource: Int, val deckResource: Int) {
    init {
        button.setImageResource(deckResource)
    }

    private var _revealed: Boolean = false
    var revealed: Boolean
        get() = _revealed
        set(value) {
            _revealed = value
            if (value) {
                button.setImageResource(tileResource)
            } else {
                button.setImageResource(deckResource)
            }
        }

    fun removeOnClickListener() {
        button.setOnClickListener(null)
    }
}

enum class GameStates {
    Matching, Match, NoMatch, Finished
}

class MemoryGameLogic(private val maxMatches: Int) {
    private var valueFunctions: MutableList<() -> Int> = mutableListOf()
    private var matches: Int = 0

    fun process(value: () -> Int): GameStates {
        if (valueFunctions.size < 1) {
            valueFunctions.add(value)
            return GameStates.Matching
        }
        valueFunctions.add(value)
        val result = valueFunctions[0]() == valueFunctions[1]()
        matches += if (result) 1 else 0
        valueFunctions.clear()
        return when (result) {
            true -> if (matches == maxMatches) GameStates.Finished else GameStates.Match
            false -> GameStates.NoMatch
        }
    }
}

data class MemoryGameEvent(
    val tiles: List<Tile>,
    val state: GameStates
)

class MemoryBoardView(
    private val gridLayout: GridLayout,
    private val cols: Int,
    private val rows: Int
) {
    private val tiles: MutableMap<String, Tile> = mutableMapOf()

    private val icons: List<Int> = listOf(
        android.R.drawable.ic_menu_camera, android.R.drawable.ic_menu_call,
        android.R.drawable.ic_menu_compass, android.R.drawable.ic_menu_directions,
        android.R.drawable.ic_menu_gallery, android.R.drawable.ic_menu_info_details,
        android.R.drawable.ic_menu_mapmode, android.R.drawable.ic_menu_myplaces,
        android.R.drawable.ic_menu_search, android.R.drawable.ic_menu_share,
        android.R.drawable.ic_menu_view, android.R.drawable.ic_menu_zoom,
        android.R.drawable.ic_input_add, android.R.drawable.ic_input_delete,
        android.R.drawable.ic_media_play, android.R.drawable.ic_media_pause,
        android.R.drawable.ic_media_next, android.R.drawable.ic_media_previous
    )

    private val deckResource: Int = android.R.drawable.ic_menu_help

    private var onGameChangeStateListener: (MemoryGameEvent) -> Unit = { }
    private val matchedPair: Stack<Tile> = Stack()
    private val logic: MemoryGameLogic = MemoryGameLogic(cols * rows / 2)

    init {
        val shuffledIcons: MutableList<Int> = mutableListOf<Int>().also {
            val neededPairs = cols * rows / 2
            it.addAll(icons.subList(0, neededPairs))
            it.addAll(icons.subList(0, neededPairs))
            it.shuffle()
        }

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val btn = ImageButton(gridLayout.context).also {
                    it.tag = "${row}x${col}"
                    val layoutParams = GridLayout.LayoutParams()
                    layoutParams.width = 0
                    layoutParams.height = 0
                    layoutParams.setGravity(Gravity.CENTER)
                    layoutParams.columnSpec = GridLayout.spec(col, 1, 1f)
                    layoutParams.rowSpec = GridLayout.spec(row, 1, 1f)
                    it.layoutParams = layoutParams
                    gridLayout.addView(it)
                }

                val resourceImage = shuffledIcons.removeAt(0)
                addTile(btn, resourceImage)
            }
        }
    }

    private fun onClickTile(v: View) {
        val tile = tiles[v.tag.toString()]
        if (tile != null) {
            matchedPair.push(tile)
            val matchResult = logic.process { tile.tileResource }
            onGameChangeStateListener(MemoryGameEvent(matchedPair.toList(), matchResult))
            if (matchResult != GameStates.Matching) {
                matchedPair.clear()
            }
        }
    }

    fun setOnGameChangeListener(listener: (event: MemoryGameEvent) -> Unit) {
        onGameChangeStateListener = listener
    }

    private fun addTile(button: ImageButton, resourceImage: Int) {
        button.setOnClickListener(::onClickTile)
        val tile = Tile(button, resourceImage, deckResource)
        tiles[button.tag.toString()] = tile
    }

    // ZMIANA 3: Metody stanu dla widoku
    fun getState(): IntArray {
        val state = IntArray(cols * rows)
        var index = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val tile = tiles["${row}x${col}"]
                state[index] = if (tile?.revealed == true) tile.tileResource else -1
                index++
            }
        }
        return state
    }

    fun setState(state: IntArray) {
        var index = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val savedRes = state[index]
                if (savedRes != -1) {
                    val tile = tiles["${row}x${col}"]
                    tile?.revealed = true
                    tile?.button?.setImageResource(savedRes)
                    tile?.removeOnClickListener()
                }
                index++
            }
        }
    }
}