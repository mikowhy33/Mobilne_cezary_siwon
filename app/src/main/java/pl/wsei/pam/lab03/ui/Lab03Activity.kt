package pl.wsei.pam.lab03.ui

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import pl.wsei.pam.lab01.R
import java.util.Random
import java.util.Stack

/**
 * Aktywność obsługująca grę Memory.
 * Odpowiada za inicjalizację planszy, obsługę dźwięków oraz animacje kart.
 */
class Lab03Activity : AppCompatActivity() {

    private lateinit var mBoard: GridLayout
    private lateinit var mBoardModel: MemoryBoardView

    private lateinit var completionPlayer: MediaPlayer
    private lateinit var negativePlayer: MediaPlayer
    
    private var isSound: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab03)

        val size = intent.getIntArrayExtra("size") ?: intArrayOf(3, 3)
        val rows = size[0]
        val cols = size[1]

        mBoard = findViewById(R.id.memory_board)
        mBoard.columnCount = cols
        mBoard.rowCount = rows

        if (savedInstanceState != null) {
            isSound = savedInstanceState.getBoolean("is_sound", true)
            val savedState = savedInstanceState.getIntArray("game_state")
            mBoardModel = MemoryBoardView(mBoard, cols, rows)
            if (savedState != null) {
                mBoardModel.setState(savedState)
            }
        } else {
            mBoardModel = MemoryBoardView(mBoard, cols, rows)
        }
        
        // Ustawienie początkowego stanu dźwięku przycisków
        mBoardModel.setSoundEffectsEnabled(isSound)

        mBoardModel.setOnGameChangeListener { e ->
            when (e.state) {
                GameStates.Matching -> {
                    e.tiles.forEach { it.revealed = true }
                }
                GameStates.Match -> {
                    if (isSound) {
                        completionPlayer.start()
                    }
                    e.tiles.forEach { tile ->
                        tile.revealed = true
                        animatePairedButton(tile.button) { }
                    }
                }
                GameStates.NoMatch -> {
                    if (isSound) {
                        negativePlayer.start()
                    }
                    e.tiles.forEach { tile ->
                        tile.revealed = true
                        animateUnpairedButton(tile.button) {
                            tile.revealed = false
                        }
                    }
                }
                GameStates.Finished -> {
                    if (isSound) {
                        completionPlayer.start()
                    }
                    e.tiles.forEach { tile ->
                        tile.revealed = true
                        animatePairedButton(tile.button) {}
                    }
                    Toast.makeText(this, "Game finished", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.board_activity_menu, menu)
        
        val soundItem = menu.findItem(R.id.board_activity_sound)
        if (isSound) {
            soundItem.setIcon(R.drawable.baseline_volume_up_24)
        } else {
            soundItem.setIcon(R.drawable.baseline_volume_off_24)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.board_activity_sound -> {
                isSound = !isSound
                // Wyłączenie/włączenie dźwięku systemowego kliknięcia przycisków
                mBoardModel.setSoundEffectsEnabled(isSound)
                
                if (isSound) {
                    Toast.makeText(this, "Sound turn on", Toast.LENGTH_SHORT).show()
                    item.setIcon(R.drawable.baseline_volume_up_24)
                } else {
                    Toast.makeText(this, "Sound turn off", Toast.LENGTH_SHORT).show()
                    item.setIcon(R.drawable.baseline_volume_off_24)
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        completionPlayer = MediaPlayer.create(applicationContext, R.raw.completion)
        negativePlayer = MediaPlayer.create(applicationContext, R.raw.negative_guitar)
    }

    override fun onPause() {
        super.onPause()
        completionPlayer.release()
        negativePlayer.release()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray("game_state", mBoardModel.getState())
        outState.putBoolean("is_sound", isSound)
    }

    // =====================================================================
    // METODY ANIMACJI
    // =====================================================================

    private fun animatePairedButton(button: ImageButton, action: () -> Unit) {
        val set = AnimatorSet()
        val random = Random()
        button.pivotX = random.nextFloat() * 200f
        button.pivotY = random.nextFloat() * 200f

        val rotation = ObjectAnimator.ofFloat(button, "rotation", 1080f)
        val scallingX = ObjectAnimator.ofFloat(button, "scaleX", 1f, 4f)
        val scallingY = ObjectAnimator.ofFloat(button, "scaleY", 1f, 4f)
        val fade = ObjectAnimator.ofFloat(button, "alpha", 1f, 0f)

        set.startDelay = 500
        set.duration = 2000
        set.interpolator = DecelerateInterpolator()
        set.playTogether(rotation, scallingX, scallingY, fade)

        set.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animator: Animator) {}
            override fun onAnimationEnd(animator: Animator) {
                button.scaleX = 1f
                button.scaleY = 1f
                button.alpha = 0.0f
                action()
            }
            override fun onAnimationCancel(animator: Animator) {}
            override fun onAnimationRepeat(animator: Animator) {}
        })
        set.start()
    }

    private fun animateUnpairedButton(button: ImageButton, action: () -> Unit) {
        val set = AnimatorSet()

        button.pivotX = button.width / 2f
        button.pivotY = button.height / 2f

        val rotation = ObjectAnimator.ofFloat(button, "rotation", 0f, -15f, 15f, -15f, 15f, 0f)

        set.duration = 500
        set.play(rotation)

        set.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animator: Animator) {}
            override fun onAnimationEnd(animator: Animator) {
                action()
            }
            override fun onAnimationCancel(animator: Animator) {}
            override fun onAnimationRepeat(animator: Animator) {}
        })
        set.start()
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

    /**
     * Włącza lub wyłącza dźwięki systemowe kliknięcia dla wszystkich przycisków na planszy.
     */
    fun setSoundEffectsEnabled(enabled: Boolean) {
        tiles.values.forEach { it.button.isSoundEffectsEnabled = enabled }
    }
}
