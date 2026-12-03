package com.almizan.lawfirm.domain

data class InheritanceRequest(
    val netEstate: Double,
    val deceasedIsMale: Boolean,
    val hasHusband: Boolean = false,
    val wives: Int = 0,
    val hasFather: Boolean = false,
    val hasMother: Boolean = false,
    val sons: Int = 0,
    val daughters: Int = 0,
    val fullBrothers: Int = 0,
    val fullSisters: Int = 0
)

data class HeirShare(
    val name: String,
    val count: Int,
    val shareDescription: String,
    val fraction: Double,
    val totalAmount: Double
)

object InheritanceCalculator {
    fun calculate(req: InheritanceRequest): List<HeirShare> {
        val hasDescendants = req.sons > 0 || req.daughters > 0
        val hasMaleDescendant = req.sons > 0

        data class Slot(
            val name: String,
            val count: Int,
            val desc: String,
            val fixed: Double,
            val asabahWeight: Int,
            val isSpouse: Boolean
        )

        val slots = mutableListOf<Slot>()
        if (!req.deceasedIsMale && req.hasHusband) {
            val f = if (hasDescendants) 0.25 else 0.5
            slots += Slot("الزوج", 1, if (hasDescendants) "١/٤ فرضاً" else "١/٢ فرضاً", f, 0, true)
        }
        if (req.deceasedIsMale && req.wives > 0) {
            val f = if (hasDescendants) 0.125 else 0.25
            slots += Slot("الزوجات", req.wives, if (hasDescendants) "١/٨ فرضاً" else "١/٤ فرضاً", f, 0, true)
        }
        if (req.hasMother) {
            val siblings = req.fullBrothers + req.fullSisters
            val f = if (hasDescendants || siblings >= 2) 1.0 / 6.0 else 1.0 / 3.0
            slots += Slot("الأم", 1, if (f < 0.2) "١/٦ فرضاً" else "١/٣ فرضاً", f, 0, false)
        }
        if (req.hasFather) {
            when {
                hasMaleDescendant -> slots += Slot("الأب", 1, "١/٦ فرضاً", 1.0 / 6.0, 0, false)
                hasDescendants -> slots += Slot("الأب", 1, "١/٦ + الباقي تعصيباً", 1.0 / 6.0, 1, false)
                else -> slots += Slot("الأب", 1, "الباقي تعصيباً", 0.0, 1, false)
            }
        }
        if (req.sons > 0) {
            slots += Slot("الأبناء", req.sons, "تعصيباً (للذكر مثل حظ الأنثيين)", 0.0, req.sons * 2, false)
        }
        if (req.daughters > 0) {
            if (req.sons > 0) {
                slots += Slot("البنات", req.daughters, "تعصيباً بالغير", 0.0, req.daughters, false)
            } else {
                val f = if (req.daughters == 1) 0.5 else 2.0 / 3.0
                slots += Slot("البنات", req.daughters, if (req.daughters == 1) "١/٢ فرضاً" else "٢/٣ فرضاً", f, 0, false)
            }
        }
        if (!req.hasFather && !hasMaleDescendant) {
            if (req.fullBrothers > 0) {
                slots += Slot("الإخوة الأشقاء", req.fullBrothers, "تعصيباً", 0.0, req.fullBrothers * 2, false)
            }
            if (req.fullSisters > 0) {
                if (req.fullBrothers > 0 || req.daughters > 0) {
                    slots += Slot("الأخوات الشقيقات", req.fullSisters, "تعصيباً", 0.0, req.fullSisters, false)
                } else {
                    val f = if (req.fullSisters == 1) 0.5 else 2.0 / 3.0
                    slots += Slot("الأخوات الشقيقات", req.fullSisters, if (req.fullSisters == 1) "١/٢ فرضاً" else "٢/٣ فرضاً", f, 0, false)
                }
            }
        }

        val totalFixed = slots.sumOf { it.fixed }
        val totalAsabah = slots.sumOf { it.asabahWeight }

        return slots.map { s ->
            val finalFrac = when {
                totalFixed > 1.0 -> s.fixed / totalFixed // العول
                totalAsabah > 0 -> s.fixed + (1.0 - totalFixed) * (s.asabahWeight.toDouble() / totalAsabah)
                totalFixed < 1.0 -> {
                    val spouseSum = slots.filter { it.isSpouse }.sumOf { it.fixed }
                    val nonSpouseSum = slots.filter { !it.isSpouse }.sumOf { it.fixed }
                    if (s.isSpouse || nonSpouseSum <= 0.0) s.fixed
                    else (s.fixed / nonSpouseSum) * (1.0 - spouseSum) // الرد
                }
                else -> s.fixed
            }
            HeirShare(s.name, s.count, s.desc, finalFrac, req.netEstate * finalFrac)
        }
    }
}
