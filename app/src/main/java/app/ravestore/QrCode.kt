package app.ravestore

/**
 * Minimal QR encoder (byte mode, ECC level M, versions 1-10) written
 * from the QR spec so the app needs no extra library for QR sharing.
 * Pure Kotlin with no Android dependencies, so it is unit-testable.
 *
 * Capacity at level M is 213 bytes (version 10), plenty for a GitHub
 * repo URL. A fixed mask (0) is used; any mask yields a valid,
 * scannable symbol, and the format information declares which one.
 */
object QrCode {

    /** A finished symbol: [size] x [size] modules, true = dark. */
    class Matrix(val version: Int, val modules: Array<BooleanArray>) {
        val size: Int get() = modules.size
        operator fun get(x: Int, y: Int): Boolean = modules[y][x]
    }

    private const val MASK = 0

    // ECC level M block table, versions 1..10:
    // (ec codewords per block, group1 blocks, group1 data cw,
    //  group2 blocks, group2 data cw)
    private val BLOCKS = arrayOf(
        intArrayOf(10, 1, 16, 0, 0),
        intArrayOf(16, 1, 28, 0, 0),
        intArrayOf(26, 1, 44, 0, 0),
        intArrayOf(18, 2, 32, 0, 0),
        intArrayOf(24, 2, 43, 0, 0),
        intArrayOf(16, 4, 27, 0, 0),
        intArrayOf(18, 4, 31, 0, 0),
        intArrayOf(22, 2, 38, 2, 39),
        intArrayOf(22, 3, 36, 2, 37),
        intArrayOf(26, 4, 43, 1, 44)
    )

    private val ALIGNMENT = arrayOf(
        intArrayOf(),
        intArrayOf(6, 18),
        intArrayOf(6, 22),
        intArrayOf(6, 26),
        intArrayOf(6, 30),
        intArrayOf(6, 34),
        intArrayOf(6, 22, 38),
        intArrayOf(6, 24, 42),
        intArrayOf(6, 26, 46),
        intArrayOf(6, 28, 50)
    )

    private val REMAINDER_BITS = intArrayOf(0, 7, 7, 7, 7, 7, 0, 0, 0, 0)

    // GF(256) tables, primitive polynomial x^8+x^4+x^3+x^2+1 (0x11D).
    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) GF_EXP[i] = GF_EXP[i - 255]
    }

    private fun gfMul(a: Int, b: Int): Int =
        if (a == 0 || b == 0) 0 else GF_EXP[GF_LOG[a] + GF_LOG[b]]

    /** Reed-Solomon error correction codewords for one block. */
    private fun reedSolomon(data: IntArray, ecLength: Int): IntArray {
        // Generator polynomial coefficients (highest degree first).
        var generator = intArrayOf(1)
        for (i in 0 until ecLength) {
            val next = IntArray(generator.size + 1)
            for (j in generator.indices) {
                next[j] = next[j] xor generator[j]
                next[j + 1] = next[j + 1] xor gfMul(generator[j], GF_EXP[i])
            }
            generator = next
        }
        val result = IntArray(ecLength)
        for (byte in data) {
            val factor = byte xor result[0]
            System.arraycopy(result, 1, result, 0, ecLength - 1)
            result[ecLength - 1] = 0
            if (factor != 0) {
                for (j in 0 until ecLength) {
                    result[j] = result[j] xor gfMul(generator[j + 1], factor)
                }
            }
        }
        return result
    }

    private class BitBuffer {
        val bits = ArrayList<Boolean>()
        fun append(value: Int, length: Int) {
            for (i in length - 1 downTo 0) bits.add((value ushr i) and 1 == 1)
        }
        val size: Int get() = bits.size
    }

    /**
     * Encodes [text] as UTF-8 bytes. Returns null when it does not
     * fit in a version 10-M symbol (213 bytes).
     */
    fun encode(text: String): Matrix? {
        val bytes = text.toByteArray(Charsets.UTF_8)
        for (version in 1..10) {
            val block = BLOCKS[version - 1]
            val dataCapacity = block[1] * block[2] + block[3] * block[4]
            val countBits = if (version <= 9) 8 else 16
            if (4 + countBits + bytes.size * 8 > dataCapacity * 8) continue
            return build(version, bytes, dataCapacity)
        }
        return null
    }

    private fun build(version: Int, bytes: ByteArray, dataCapacity: Int): Matrix {
        val buffer = BitBuffer()
        buffer.append(0b0100, 4) // byte mode
        buffer.append(bytes.size, if (version <= 9) 8 else 16)
        for (b in bytes) buffer.append(b.toInt() and 0xFF, 8)
        // Terminator + pad to a codeword boundary.
        val capacityBits = dataCapacity * 8
        buffer.append(0, minOf(4, capacityBits - buffer.size))
        while (buffer.size % 8 != 0) buffer.append(0, 1)
        // Pad bytes 0xEC, 0x11 alternating.
        var pad = 0xEC
        while (buffer.size < capacityBits) {
            buffer.append(pad, 8)
            pad = pad xor 0xEC xor 0x11
        }
        val dataCodewords = IntArray(dataCapacity)
        for (i in dataCodewords.indices) {
            var value = 0
            for (j in 0 until 8) {
                value = (value shl 1) or if (buffer.bits[i * 8 + j]) 1 else 0
            }
            dataCodewords[i] = value
        }

        // Split into blocks, compute ECC, interleave.
        val spec = BLOCKS[version - 1]
        val ecPerBlock = spec[0]
        val blocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var offset = 0
        for (group in 0..1) {
            val count = spec[1 + group * 2]
            val length = spec[2 + group * 2]
            repeat(count) {
                val blockData = dataCodewords.copyOfRange(offset, offset + length)
                blocks.add(blockData)
                ecBlocks.add(reedSolomon(blockData, ecPerBlock))
                offset += length
            }
        }
        val finalBits = BitBuffer()
        val maxData = blocks.maxOf { it.size }
        for (i in 0 until maxData) {
            for (blockData in blocks) {
                if (i < blockData.size) finalBits.append(blockData[i], 8)
            }
        }
        for (i in 0 until ecPerBlock) {
            for (ec in ecBlocks) finalBits.append(ec[i], 8)
        }
        repeat(REMAINDER_BITS[version - 1]) { finalBits.append(0, 1) }

        return draw(version, finalBits.bits)
    }

    private fun draw(version: Int, dataBits: List<Boolean>): Matrix {
        val size = version * 4 + 17
        val modules = Array(size) { BooleanArray(size) }
        val isFunction = Array(size) { BooleanArray(size) }

        fun set(x: Int, y: Int, dark: Boolean) {
            if (x in 0 until size && y in 0 until size) {
                modules[y][x] = dark
                isFunction[y][x] = true
            }
        }

        // Timing patterns.
        for (i in 0 until size) {
            set(i, 6, i % 2 == 0)
            set(6, i, i % 2 == 0)
        }
        // Finder patterns with separators.
        fun finder(cx: Int, cy: Int) {
            for (dy in -4..4) {
                for (dx in -4..4) {
                    val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                    set(cx + dx, cy + dy, dist != 2 && dist != 4)
                }
            }
        }
        finder(3, 3)
        finder(size - 4, 3)
        finder(3, size - 4)

        // Alignment patterns.
        val centers = ALIGNMENT[version - 1]
        for (cy in centers) {
            for (cx in centers) {
                // Skip the three corners overlapping finder patterns.
                val overlapsFinder =
                    (cx == centers.first() && cy == centers.first()) ||
                        (cx == centers.first() && cy == centers.last()) ||
                        (cx == centers.last() && cy == centers.first())
                if (overlapsFinder) continue
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        set(cx + dx, cy + dy, maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) != 1)
                    }
                }
            }
        }

        // Reserve format information areas (filled in at the end).
        for (i in 0..8) {
            if (i != 6) {
                set(8, i, false)
                set(i, 8, false)
            }
        }
        for (i in 0 until 8) {
            set(size - 1 - i, 8, false)
            set(8, size - 1 - i, false)
        }
        // Dark module.
        set(8, size - 8, true)

        // Version information for versions 7+.
        if (version >= 7) {
            var rem = version
            repeat(12) { rem = (rem shl 1) xor if (rem ushr 11 != 0) 0x1F25 else 0 }
            val versionBits = (version shl 12) or rem
            for (i in 0 until 18) {
                val dark = (versionBits ushr i) and 1 == 1
                set(size - 11 + i % 3, i / 3, dark)
                set(i / 3, size - 11 + i % 3, dark)
            }
        }

        // Place data bits in the zigzag, applying mask 0
        // ((row + column) % 2 == 0 flips the module).
        var bitIndex = 0
        var upward = true
        var x = size - 1
        while (x >= 1) {
            if (x == 6) x = 5 // skip the vertical timing column
            val ys = if (upward) (size - 1 downTo 0) else (0 until size)
            for (y in ys) {
                for (dx in 0..1) {
                    val cx = x - dx
                    if (!isFunction[y][cx]) {
                        var dark = bitIndex < dataBits.size && dataBits[bitIndex]
                        bitIndex++
                        if ((cx + y) % 2 == 0) dark = !dark
                        modules[y][cx] = dark
                    }
                }
            }
            x -= 2
            upward = !upward
        }

        // Format information: ECC level M = 00, then mask bits,
        // BCH(15,5) with generator 0x537, XOR mask 0x5412.
        val formatData = MASK // (0b00 shl 3) or MASK
        var rem = formatData
        repeat(10) { rem = (rem shl 1) xor if (rem ushr 9 != 0) 0x537 else 0 }
        val formatBits = ((formatData shl 10) or rem) xor 0x5412
        fun formatBit(i: Int): Boolean = (formatBits ushr i) and 1 == 1
        // First copy, around the top-left finder.
        for (i in 0..5) set(8, i, formatBit(i))
        set(8, 7, formatBit(6))
        set(8, 8, formatBit(7))
        set(7, 8, formatBit(8))
        for (i in 9..14) set(14 - i, 8, formatBit(i))
        // Second copy, split along the other two finders.
        for (i in 0..7) set(size - 1 - i, 8, formatBit(i))
        for (i in 8..14) set(8, size - 15 + i, formatBit(i))
        set(8, size - 8, true) // dark module again

        return Matrix(version, modules)
    }
}
