package com.example.juegosretro3000.BlackJack

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.media.MediaPlayer
import com.example.juegosretro3000.R
import com.example.juegosretro3000.menu.MenuActivity

class BlackJackActivity : AppCompatActivity() {

    private lateinit var playerCardsRow1: LinearLayout
    private lateinit var playerCardsRow2: LinearLayout
    private lateinit var dealerCardsRow1: LinearLayout
    private lateinit var dealerCardsRow2: LinearLayout
    private lateinit var statusView: TextView
    private lateinit var dealBtn: Button
    private lateinit var hitBtn: Button
    private lateinit var standBtn: Button
    private lateinit var btnSalir: Button

    private var deck = mutableListOf<String>()
    private var playerHand = mutableListOf<String>()
    private var dealerHand = mutableListOf<String>()
    private var gameActive = false
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blackjack)

        playerCardsRow1 = findViewById(R.id.playerCardsRow1)
        playerCardsRow2 = findViewById(R.id.playerCardsRow2)
        dealerCardsRow1 = findViewById(R.id.dealerCardsRow1)
        dealerCardsRow2 = findViewById(R.id.dealerCardsRow2)
        statusView = findViewById(R.id.status)
        dealBtn = findViewById(R.id.dealBtn)
        hitBtn = findViewById(R.id.hitBtn)
        standBtn = findViewById(R.id.standBtn)
        btnSalir = findViewById(R.id.btnSalir)

        hitBtn.isEnabled = false
        standBtn.isEnabled = false

        dealBtn.setOnClickListener { deal() }
        hitBtn.setOnClickListener { hit() }
        standBtn.setOnClickListener { stand() }

        btnSalir.setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            val intent = Intent(this, MenuActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        // Start background music
        mediaPlayer = MediaPlayer.create(this, R.raw.background)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        mediaPlayer?.let {
            try {
                if (!it.isPlaying) {
                    it.start()
                }
            } catch (_: Exception) {}
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    // ANIMATED DEAL
    private fun deal() {
        deck = createDeck().shuffled().toMutableList()
        playerHand.clear()
        dealerHand.clear()
        gameActive = true

        updateViews(hideDealerHole = true) // Limpia la mesa

        dealBtn.isEnabled = false
        hitBtn.isEnabled = false
        standBtn.isEnabled = false

        // Secuencia de animación (reparte 4 cartas con delay)
        val handler = android.os.Handler(mainLooper)
        val dealSequence = listOf(
            { addPlayerCard(drawCard(), animate = true) },
            { addDealerCard(drawCard(), animate = true, isHole = false) },
            { addPlayerCard(drawCard(), animate = true) },
            { addDealerCard(drawCard(), animate = true, isHole = true) }
        )

        fun nextCard(index: Int) {
            if (index < dealSequence.size) {
                dealSequence[index]()
                handler.postDelayed({ nextCard(index + 1) }, 350)
            } else {
                statusView.text = "Tu turno!"
                hitBtn.isEnabled = true
                standBtn.isEnabled = true
                if (handValue(playerHand) == 21) {
                    endGame("Blackjack! Ganaste!")
                }
            }
        }
        nextCard(0)
    }

    private fun addPlayerCard(card: String, animate: Boolean = false) {
        playerHand.add(card)
        updateViews(hideDealerHole = true, animateLastPlayer = animate)
    }

    private fun addDealerCard(card: String, animate: Boolean = false, isHole: Boolean = false) {
        dealerHand.add(card)
        updateViews(hideDealerHole = isHole, animateLastDealer = animate)
    }

    private fun hit() {
        if (!gameActive) return
        addPlayerCard(drawCard(), animate = true)
        val value = handValue(playerHand)
        when {
            value > 21 -> endGame("Te pasaste! Gano el dealer!")
            value == 21 -> stand()
        }
    }

    private fun stand() {
        if (!gameActive) return
        // Descubre la carta oculta del dealer
        updateViews(hideDealerHole = false)

        // Dealer's turn
        val handler = android.os.Handler(mainLooper)
        fun dealerAction() {
            if (handValue(dealerHand) < 17) {
                addDealerCard(drawCard(), animate = true)
                handler.postDelayed({ dealerAction() }, 350)
            } else {
                val playerValue = handValue(playerHand)
                val dealerValue = handValue(dealerHand)
                val result = when {
                    dealerValue > 21 -> "El dealer se pasó! Ganaste!"
                    dealerValue == playerValue -> "¡Empate!"
                    playerValue > dealerValue -> "Ganaste!"
                    else -> "El dealer ganó!"
                }
                endGame(result)
            }
        }
        handler.postDelayed({ dealerAction() }, 350)
    }

    private fun endGame(result: String) {
        gameActive = false
        statusView.text = result
        dealBtn.isEnabled = true
        hitBtn.isEnabled = false
        standBtn.isEnabled = false
        updateViews(hideDealerHole = false)
    }

    /**
     * Mostrar cartas en dos filas si son más de 4.
     * Solo anima la última carta agregada (si animateLastPlayer/dealer es true).
     */
    private fun updateViews(
        hideDealerHole: Boolean,
        animateLastPlayer: Boolean = false,
        animateLastDealer: Boolean = false
    ) {
        // Jugador
        playerCardsRow1.removeAllViews()
        playerCardsRow2.removeAllViews()
        for ((i, card) in playerHand.withIndex()) {
            val targetRow = if (i < 4) playerCardsRow1 else playerCardsRow2
            val animate = animateLastPlayer && (i == playerHand.lastIndex)
            addCardImageToRow(targetRow, card, animate)
        }

        // Dealer
        dealerCardsRow1.removeAllViews()
        dealerCardsRow2.removeAllViews()
        for ((i, card) in dealerHand.withIndex()) {
            val targetRow = if (i < 4) dealerCardsRow1 else dealerCardsRow2
            // Si está oculta la carta y es la última repartida, muestra "back"
            val showBack = hideDealerHole && i == dealerHand.lastIndex && gameActive
            val animate = animateLastDealer && (i == dealerHand.lastIndex)
            addCardImageToRow(targetRow, if (showBack) "back" else card, animate)
        }
    }

    // Animación solo para la carta nueva
    private fun addCardImageToRow(row: LinearLayout, card: String, animate: Boolean = false) {
        val imageView = ImageView(this)
        val imgRes = getCardDrawable(card)
        if (imgRes != 0) imageView.setImageResource(imgRes)
        val params = LinearLayout.LayoutParams(200, 250)
        params.marginEnd = 8
        imageView.layoutParams = params

        if (animate) {
            imageView.scaleX = 0f
            imageView.scaleY = 0f
            imageView.alpha = 0f
            row.addView(imageView)
            imageView.animate()
                .scaleX(1f).scaleY(1f).alpha(1f)
                .setDuration(250)
                .start()
        } else {
            imageView.scaleX = 1f
            imageView.scaleY = 1f
            imageView.alpha = 1f
            row.addView(imageView)
        }
    }

    private fun getCardDrawable(card: String): Int {
        if (card == "back") return resources.getIdentifier("back", "drawable", packageName)
        val value = card.dropLast(1).lowercase()
        val suit = when (card.last()) {
            '♠' -> "s"
            '♥' -> "h"
            '♦' -> "d"
            '♣' -> "c"
            else -> ""
        }
        val resName = suit + value
        return resources.getIdentifier(resName, "drawable", packageName)
    }

    private fun drawCard(): String {
        if (deck.isEmpty()) deck = createDeck().shuffled().toMutableList()
        return deck.removeAt(0)
    }

    private fun createDeck(): List<String> {
        val suits = listOf("♠", "♥", "♦", "♣")
        val values = listOf("A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K")
        return suits.flatMap { suit -> values.map { v -> "$v$suit" } }
    }

    private fun handValue(hand: List<String>): Int {
        var total = 0
        var aces = 0
        for (card in hand) {
            val value = card.dropLast(1)
            total += when (value) {
                "A" -> {
                    aces += 1
                    11
                }
                "K", "Q", "J" -> 10
                else -> value.toInt()
            }
        }
        while (total > 21 && aces > 0) {
            total -= 10
            aces -= 1
        }
        return total
    }
}