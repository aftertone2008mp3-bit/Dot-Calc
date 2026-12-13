package com.example.engine

enum class NumberBase(val radix: Int, val label: String) {
    HEX(16, "HEX"),
    DEC(10, "DEC"),
    OCT(8, "OCT"),
    BIN(2, "BIN")
}

enum class BitWidth(val bits: Int, val label: String) {
    QWORD(64, "64-BIT"),
    DWORD(32, "32-BIT"),
    WORD(16, "16-BIT"),
    BYTE(8, "8-BIT")
}

enum class BitwiseOp(val symbol: String) {
    ADD("+"),
    SUB("−"),
    MUL("×"),
    DIV("÷"),
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    LSH("<<"),
    RSH(">>")
}

object ProgrammerEngine {

    fun maskValue(value: Long, width: BitWidth): Long {
        return when (width) {
            BitWidth.QWORD -> value
            BitWidth.DWORD -> value and 0xFFFFFFFFL
            BitWidth.WORD -> value and 0xFFFFL
            BitWidth.BYTE -> value and 0xFFL
        }
    }

    fun toSignedValue(masked: Long, width: BitWidth): Long {
        val m = maskValue(masked, width)
        return when (width) {
            BitWidth.QWORD -> m
            BitWidth.DWORD -> m.toInt().toLong()
            BitWidth.WORD -> m.toShort().toLong()
            BitWidth.BYTE -> m.toByte().toLong()
        }
    }

    fun parseInput(raw: String, base: NumberBase, width: BitWidth): Long? {
        val clean = raw.trim().replace(" ", "")
        if (clean.isEmpty() || clean == "-") return 0L
        val parsed = if (base == NumberBase.DEC) {
            clean.toLongOrNull(10)
        } else {
            java.lang.Long.parseUnsignedLong(clean.removePrefix("-"), base.radix)
        }
        return parsed?.let { maskValue(it, width) }
    }

    fun formatInBase(value: Long, base: NumberBase, width: BitWidth): String {
        val masked = maskValue(value, width)
        return when (base) {
            NumberBase.DEC -> toSignedValue(masked, width).toString()
            NumberBase.HEX -> {
                val hex = java.lang.Long.toUnsignedString(masked, 16).uppercase()
                hex.reversed().chunked(4).joinToString(" ").reversed()
            }
            NumberBase.OCT -> {
                val oct = java.lang.Long.toUnsignedString(masked, 8)
                oct.reversed().chunked(3).joinToString(" ").reversed()
            }
            NumberBase.BIN -> {
                val bin = java.lang.Long.toUnsignedString(masked, 2)
                bin.reversed().chunked(4).joinToString(" ").reversed()
            }
        }
    }

    fun bitwiseNot(value: Long, width: BitWidth): Long {
        return maskValue(value.inv(), width)
    }

    fun applyBinaryOp(left: Long, right: Long, op: BitwiseOp, width: BitWidth): Result<Long> {
        val aSigned = toSignedValue(left, width)
        val bSigned = toSignedValue(right, width)
        val aMask = maskValue(left, width)
        val bMask = maskValue(right, width)

        val raw = when (op) {
            BitwiseOp.ADD -> aSigned + bSigned
            BitwiseOp.SUB -> aSigned - bSigned
            BitwiseOp.MUL -> aSigned * bSigned
            BitwiseOp.DIV -> {
                if (bSigned == 0L) return Result.failure(ArithmeticException("DIV BY ZERO"))
                aSigned / bSigned
            }
            BitwiseOp.AND -> aMask and bMask
            BitwiseOp.OR -> aMask or bMask
            BitwiseOp.XOR -> aMask xor bMask
            BitwiseOp.LSH -> {
                val shift = (bMask and 0x3FL).toInt()
                if (shift >= width.bits) 0L else aMask shl shift
            }
            BitwiseOp.RSH -> {
                val shift = (bMask and 0x3FL).toInt()
                if (shift >= width.bits) 0L else aMask ushr shift
            }
        }
        return Result.success(maskValue(raw, width))
    }
}
