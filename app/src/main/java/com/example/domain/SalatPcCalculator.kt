package com.example.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ======================================================================
//  SALATPC — Code intégré intégralement (méthode, constantes et
//  précision strictement identiques au fichier fourni salat_calcul.kt)
// ======================================================================

data class SalatPcTime(val hour: Int, val minute: Int) {
    val isValid: Boolean get() = hour < 999
}

data class SalatPcResult(
    val fajr: SalatPcTime,
    val sunrise: SalatPcTime,
    val dhuhr: SalatPcTime,
    val asr: SalatPcTime,
    val maghrib: SalatPcTime,
    val isha: SalatPcTime
)

object SalatPcCalculator {

    // ==================================================================
    //  CONSTANTES  (valeurs strictement identiques au Python)
    // ==================================================================
    val ARCSEC_TO_RAD: Double = PI / (180.0 * 3600.0)
    val RAD: Double = PI / 180.0
    val DEG: Double = 180.0 / PI
    const val RAYT: Double = 6378140.0

    private fun toDeg(rad: Double): Double = rad * DEG

    // ==================================================================
    //  NUTATION IAU 2000B
    // ==================================================================
    data class NutationTerm(
        val m1: Int, val m2: Int, val m3: Int, val m4: Int, val m5: Int,
        val AA: Int, val BB: Int, val CC: Int, val DD: Int, val EE: Int, val FF: Int
    )

    val NUTATION_TERMS = arrayOf(
        NutationTerm(0, 0, 0, 0, 1, -172064161, -174666, 33386, 92052331, 9086, 15377),
        NutationTerm(0, 0, 2, -2, 2, -13170906, -1675, 13696, 5730336, -3015, -4587),
        NutationTerm(0, 0, 2, 0, 2, -2276413, -234, 2796, 978459, -485, 1374),
        NutationTerm(0, 0, 0, 0, 2, 2074554, 207, -698, -897492, 470, -291),
        NutationTerm(0, 1, 0, 0, 0, 1475877, -3633, 11817, 73871, -184, -1924),
        NutationTerm(0, 1, 2, -2, 2, -516821, 1226, -524, 224386, -677, -174),
        NutationTerm(1, 0, 0, 0, 0, 711159, 73, -872, -6750, 0, 358),
        NutationTerm(0, 0, 2, 0, 1, -387298, -367, 380, 200728, 18, 318),
        NutationTerm(1, 0, 2, 0, 2, -301461, -36, 816, 129025, -63, 367),
        NutationTerm(0, -1, 2, -2, 2, 215829, -494, 111, -95929, 299, 132),
        NutationTerm(0, 0, 2, -2, 1, 128227, 137, 181, -68982, -9, 39),
        NutationTerm(-1, 0, 2, 0, 2, 123457, 11, 19, -53311, 32, -4),
        NutationTerm(-1, 0, 0, 2, 0, 156994, 10, -168, -1235, 0, 82),
        NutationTerm(1, 0, 0, 0, 1, 63110, 63, 27, -33228, 0, -9),
        NutationTerm(-1, 0, 0, 0, 1, -57976, -63, -189, 31429, 0, -75),
        NutationTerm(-1, 0, 2, 2, 2, -59641, -11, 149, 25543, -11, 66),
        NutationTerm(1, 0, 2, 0, 1, -51613, -42, 129, 26366, 0, 78),
        NutationTerm(-2, 0, 2, 0, 1, 45893, 50, 31, -24236, -10, 20),
        NutationTerm(0, 0, 0, 2, 0, 63384, 11, -150, -1220, 0, 29),
        NutationTerm(0, 0, 2, 2, 2, -38571, -1, 158, 16452, -11, 68),
        NutationTerm(0, -2, 2, -2, 2, 32481, 0, 0, -13870, 0, 0),
        NutationTerm(-2, 0, 0, 2, 0, -47722, 0, -18, 477, 0, -25),
        NutationTerm(2, 0, 2, 0, 2, -31046, -1, 131, 13238, -11, 59),
        NutationTerm(1, 0, 2, -2, 2, 28593, 0, -1, -12338, 10, -3),
        NutationTerm(-1, 0, 2, 0, 1, 20441, 21, 10, -10758, 0, -3),
        NutationTerm(2, 0, 0, 0, 0, 29243, 0, -74, -609, 0, 13),
        NutationTerm(0, 0, 2, 0, 0, 25887, 0, -66, -550, 0, 11),
        NutationTerm(0, 1, 0, 0, 1, -14053, -25, 79, 8551, -2, -45),
        NutationTerm(-1, 0, 0, 2, 1, 15164, 10, 11, -8001, 0, -1),
        NutationTerm(0, 2, 2, -2, 2, -15794, 72, -16, 6850, -42, -5),
        NutationTerm(0, 0, -2, 2, 0, 21783, 0, 13, -167, 0, 13),
        NutationTerm(1, 0, 0, -2, 1, -12873, -10, -37, 6953, 0, -14),
        NutationTerm(0, -1, 0, 0, 1, -12654, 11, 63, 6415, 0, 26),
        NutationTerm(-1, 0, 2, 2, 1, -10204, 0, 25, 5222, 0, 15),
        NutationTerm(0, 2, 0, 0, 0, 16707, -85, -10, 168, -1, 10),
        NutationTerm(1, 0, 2, 2, 2, -7691, 0, 44, 3268, 0, 19),
        NutationTerm(-2, 0, 2, 0, 0, -11024, 0, -14, 104, 0, 2),
        NutationTerm(0, 1, 2, 0, 2, 7566, -21, -11, -3250, 0, -5),
        NutationTerm(0, 0, 2, 2, 1, -6637, -11, 25, 3353, 0, 14),
        NutationTerm(0, -1, 2, 0, 2, -7141, 21, 8, 3070, 0, 4),
        NutationTerm(0, 0, 0, 2, 1, -6302, -11, 2, 3272, 0, 4),
        NutationTerm(1, 0, 2, -2, 1, 5800, 10, 2, -3045, 0, -1),
        NutationTerm(2, 0, 2, -2, 2, 6443, 0, -7, -2768, 0, -4),
        NutationTerm(-2, 0, 0, 2, 1, -5774, -11, -15, 3041, 0, -5),
        NutationTerm(2, 0, 2, 0, 1, -5350, 0, 21, 2695, 0, 12),
        NutationTerm(0, -1, 2, -2, 1, -4752, -11, -3, 2719, 0, -3),
        NutationTerm(0, 0, 0, -2, 1, -4940, -11, -21, 2720, 0, -9),
        NutationTerm(-1, -1, 0, 2, 0, 7350, 0, -8, -51, 0, 4),
        NutationTerm(2, 0, 0, -2, 1, 4065, 0, 6, -2206, 0, 1),
        NutationTerm(1, 0, 0, 2, 0, 6579, 0, -24, -199, 0, 2),
        NutationTerm(0, 1, 2, -2, 1, 3579, 0, 5, -1900, 0, 1),
        NutationTerm(1, -1, 0, 0, 0, 4725, 0, -6, -41, 0, 3),
        NutationTerm(-2, 0, 2, 0, 2, -3075, 0, -2, 1313, 0, -1),
        NutationTerm(3, 0, 2, 0, 2, -2904, 0, 15, 1233, 0, 7),
        NutationTerm(0, -1, 0, 2, 0, 4348, 0, -10, -81, 0, 2),
        NutationTerm(1, -1, 2, 0, 2, -2878, 0, 8, 1232, 0, 4),
        NutationTerm(0, 0, 0, 1, 0, -4230, 0, 5, -20, 0, -2),
        NutationTerm(-1, -1, 2, 2, 2, -2819, 0, 7, 1207, 0, 3),
        NutationTerm(-1, 0, 2, 0, 0, -4056, 0, 5, 40, 0, -2),
        NutationTerm(0, -1, 2, 2, 2, -2647, 0, 11, 1129, 0, 5),
        NutationTerm(-2, 0, 0, 0, 1, -2294, 0, -10, 1266, 0, -4),
        NutationTerm(1, 1, 2, 0, 2, 2481, 0, -7, -1062, 0, -3),
        NutationTerm(2, 0, 0, 0, 1, 2179, 0, -2, -1129, 0, -2),
        NutationTerm(-1, 1, 0, 1, 0, 3276, 0, 1, -9, 0, 0),
        NutationTerm(1, 1, 0, 0, 0, -3389, 0, 5, 35, 0, -2),
        NutationTerm(1, 0, 2, 0, 0, 3339, 0, -13, -107, 0, 1),
        NutationTerm(-1, 0, 2, -2, 1, -3075, 0, -2, 1313, 0, -1)
    )

    fun delaunay_arguments(t: Double): DoubleArray {
        val el = 485868.249036 + t * (1717915923.2178 + t * (31.8792 + t * (0.051635 + t * (-0.00024470))))
        val elp = 1287104.79305 + t * (129596581.0481 + t * (-0.5532 + t * (0.000136 + t * (-0.00001149))))
        val F = 335779.526232 + t * (1739527262.8478 + t * (-12.7512 + t * (-0.001037 + t * (0.00000417))))
        val D = 1072260.70369 + t * (1602961601.2090 + t * (-6.3706 + t * (0.006593 + t * (-0.00003169))))
        val Om = 450160.398036 + t * (-6962890.5431 + t * (7.4722 + t * (0.007702 + t * (-0.00005939))))
        return doubleArrayOf(
            el * ARCSEC_TO_RAD,
            elp * ARCSEC_TO_RAD,
            F * ARCSEC_TO_RAD,
            D * ARCSEC_TO_RAD,
            Om * ARCSEC_TO_RAD
        )
    }

    fun nutation_iau2000b(t: Double): Pair<Double, Double> {
        val a = delaunay_arguments(t)
        val l = a[0]
        val lp = a[1]
        val F = a[2]
        val D = a[3]
        val Om = a[4]
        var dpsi = 0.0
        var deps = 0.0
        for (term in NUTATION_TERMS) {
            val arg = term.m1 * l + term.m2 * lp + term.m3 * F + term.m4 * D + term.m5 * Om
            dpsi += (term.AA + term.BB * t) * sin(arg) + term.CC * cos(arg)
            deps += (term.DD + term.EE * t) * cos(arg) + term.FF * sin(arg)
        }
        dpsi = dpsi / 1.0e7 * ARCSEC_TO_RAD
        deps = deps / 1.0e7 * ARCSEC_TO_RAD
        dpsi += -0.135e-3 * ARCSEC_TO_RAD
        deps += 0.388e-3 * ARCSEC_TO_RAD
        return Pair(dpsi, deps)
    }

    fun mean_obliquity_iau2006(t: Double): Double {
        val eps0 = 84381.406
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t
        val t5 = t4 * t
        val eps = (eps0 - 46.836769 * t - 0.0001831 * t2 + 0.00200340 * t3 -
            0.000000576 * t4 - 0.000000434 * t5)
        return eps * ARCSEC_TO_RAD
    }

    // ==================================================================
    //  ΔT
    // ==================================================================
    val DELTA_T_TABLE = arrayOf(
        Pair(2000.0, 63.83),
        Pair(2005.0, 64.69),
        Pair(2010.0, 66.07),
        Pair(2015.0, 67.64),
        Pair(2020.0, 69.36),
        Pair(2025.0, 71.00)
    )

    fun delta_t(jd: Double): Double {
        val year = 2000.0 + (jd - 2451545.0) / 365.25
        for (i in 0 until DELTA_T_TABLE.size - 1) {
            val (y0, dt0) = DELTA_T_TABLE[i]
            val (y1, dt1) = DELTA_T_TABLE[i + 1]
            if (y0 <= year && year <= y1) {
                return dt0 + (dt1 - dt0) * (year - y0) / (y1 - y0)
            }
        }
        return if (year < 2000.0) 63.83 else 71.00 + (year - 2025.0) * 0.5
    }

    // ==================================================================
    //  SOLEIL
    // ==================================================================
    fun soleil(t: Double): Pair<Double, Double> {
        val t2 = t * t
        val L0 = 280.46646 + 36000.76983 * t + 0.0003032 * t2
        val M = 357.52911 + 35999.05029 * t - 0.0001537 * t2
        val C = ((1.914602 - 0.004817 * t - 0.000014 * t2) * sin(M * RAD) +
            (0.019993 - 0.000101 * t) * sin((2 * M) * RAD) +
            0.000289 * sin((3 * M) * RAD))
        val true_long = L0 + C
        val (dpsi, deps) = nutation_iau2000b(t)
        val eps_A = mean_obliquity_iau2006(t)
        val eps_true = eps_A + deps
        val lam = true_long * RAD + dpsi
        val sin_lam = sin(lam)
        val cos_lam = cos(lam)
        val sin_eps = sin(eps_true)
        val cos_eps = cos(eps_true)
        val sin_delta = sin_eps * sin_lam
        val delta = asin(sin_delta)
        val y = sin_lam * cos_eps
        val x = cos_lam
        val alpha = atan2(y, x)
        var E = L0 * RAD - 0.0057183 * RAD - alpha + dpsi * cos_eps
        // Émulation exacte du % Python (résultat dans [0, 2π)) :
        var eMod = (E + PI) % (2.0 * PI)
        if (eMod < 0.0) eMod += 2.0 * PI
        E = eMod - PI
        val E_heures = E / RAD / 15.0
        return Pair(toDeg(delta), E_heures)
    }

    // ==================================================================
    //  HEURE (angle horaire)
    // ==================================================================
    fun heure(H: Double, FI: Double, DELTA: Double): Double {
        var cos_ah = (sin(H * RAD) -
            sin(FI * RAD) * sin(DELTA * RAD))
        cos_ah /= (cos(FI * RAD) * cos(DELTA * RAD))
        if (abs(cos_ah) > 1.0) return 9999.0
        if (cos_ah == 0.0) return 90.0
        var ah = toDeg(acos(cos_ah))
        if (ah < 0.0) ah += 180.0
        return ah
    }

    // ==================================================================
    //  HPR  —  méthode et arrondi strictement conservés
    // ==================================================================
    fun hpr(
        IC: Double, ALG: Double, FI: Double, M: Int, J: Int,
        DJ: Double, HS_in: Double, K: Int,
        IH: Array<IntArray>, IM: Array<IntArray>, ICR: Double
    ) {
        val DJI = DJ
        val QOT = 1.0 / 86400.0
        var X = 0.0
        var NIT = 0
        var HS = HS_in
        var HHS = 0.0
        var DJcurr = DJ

        while (true) {
            val dt = delta_t(DJcurr) / 86400.0
            val DJ_TT = DJcurr + dt
            val t = (DJ_TT - 2451545.0) / 36525.0
            val (DELS, EQT) = soleil(t)

            if (K == 0) {
                HHS = 12.0 - EQT - (ALG / 15.0) + IC
                break
            }
            if (K >= 4) {
                val SH = (sin(FI * RAD) * sin(DELS * RAD) +
                    cos(FI * RAD) * cos(DELS * RAD))
                val CH = sqrt(1.0 - SH * SH)
                val TH = SH / CH
                HS = 1.0 / (1.0 + 1.0 / TH)
                HS = toDeg(atan(HS))
            }
            val AHS = heure(HS, FI, DELS)
            if (AHS > 9998.0) return
            if (K >= 4) {
                val sign = if (K % 2 == 0) 1.0 else -1.0
                HHS = 12.0 - EQT + (sign * AHS - ALG) / 15.0 + IC
                break
            }
            NIT += 1
            if (X != 0.0) {
                val XD = DJcurr - X
                if (XD <= QOT || NIT >= 6) {
                    val sign = if (K % 2 == 0) 1.0 else -1.0
                    HHS = 12.0 - EQT + (sign * AHS - ALG) / 15.0 + IC
                    break
                }
            }
            X = DJcurr
            val sign = if (K % 2 == 0) 1.0 else -1.0
            DJcurr = DJI + (12.0 + (sign * AHS) / 15.0) / 24.0
        }

        HHS += ICR / 60.0
        var IHC = HHS.toInt()
        val SMC = (HHS - IHC) * 60.0
        var MN = SMC.toInt()
        val SEC = (SMC - MN) * 60.0
        if (SEC >= 30.0) {
            MN += 1
            if (MN >= 60) {
                IHC += 1
                MN = 0
            }
        }
        IH[M - 1][J - 1] = IHC
        IM[M - 1][J - 1] = MN
    }

    /**
     * Exact entry point equivalent to SALATPC main():
     * @param J day (1-31)
     * @param M month (1-12)
     * @param IA year (e.g. 2026)
     * @param FI latitude (deg, N+)
     * @param ALG longitude (deg, E+)
     * @param IC timezone offset (hours)
     * @param elevationMeters elevation in meters (defaults to 0.0 if unset/invalid)
     */
    fun compute(
        J: Int,
        M: Int,
        IA: Int,
        FI: Double,
        ALG: Double,
        IC: Double,
        elevationMeters: Double
    ): SalatPcResult {
        val ALT_m = if (elevationMeters.isFinite()) elevationMeters else 0.0

        // Altitude angulaire (formule identique)
        var COSALT = RAYT / (ALT_m + RAYT)
        COSALT = COSALT.coerceIn(-1.0, 1.0)
        val ALT = acos(COSALT)

        // Jour julien (formule Fortran originale)
        val IFX = (7 * (IA + (M + 9) / 12)) / 4
        val IFY = (275 * M) / 9
        val FXY = IFY.toDouble() - IFX.toDouble()
        val DJ = 367.0 * IA + FXY + 1721013.5 + J

        // Tableaux (structure 12 × 31 conservée pour hpr)
        val HFS = Array(12) { IntArray(31) { 999 } }; val MFS = Array(12) { IntArray(31) { 999 } }
        val HLS = Array(12) { IntArray(31) { 999 } }; val MLS = Array(12) { IntArray(31) { 999 } }
        val HDS = Array(12) { IntArray(31) { 999 } }; val MDS = Array(12) { IntArray(31) { 999 } }
        val HAS = Array(12) { IntArray(31) { 999 } }; val MAS = Array(12) { IntArray(31) { 999 } }
        val HCS = Array(12) { IntArray(31) { 999 } }; val MCS = Array(12) { IntArray(31) { 999 } }
        val HIS = Array(12) { IntArray(31) { 999 } }; val MIS = Array(12) { IntArray(31) { 999 } }

        // Calculs (paramètres strictement identiques)
        hpr(IC, ALG, FI, M, J, DJ, -18.0, -1, HFS, MFS, 0.0)          // FEJR
        hpr(IC, ALG, FI, M, J, DJ, -0.83, 1, HLS, MLS, 0.0)           // LEVER
        hpr(IC, ALG, FI, M, J, DJ, -0.83, 0, HDS, MDS, 7.0)           // DHOHR
        hpr(IC, ALG, FI, M, J, DJ, -0.83, 6, HAS, MAS, 0.0)           // ASR
        val HS_coucher = -0.83 - toDeg(ALT)
        hpr(IC, ALG, FI, M, J, DJ, HS_coucher, 2, HCS, MCS, 2.0)      // COUCHER
        hpr(IC, ALG, FI, M, J, DJ, -18.0, 2, HIS, MIS, 0.0)           // ICHA

        return SalatPcResult(
            fajr = SalatPcTime(HFS[M - 1][J - 1], MFS[M - 1][J - 1]),
            sunrise = SalatPcTime(HLS[M - 1][J - 1], MLS[M - 1][J - 1]),
            dhuhr = SalatPcTime(HDS[M - 1][J - 1], MDS[M - 1][J - 1]),
            asr = SalatPcTime(HAS[M - 1][J - 1], MAS[M - 1][J - 1]),
            maghrib = SalatPcTime(HCS[M - 1][J - 1], MCS[M - 1][J - 1]),
            isha = SalatPcTime(HIS[M - 1][J - 1], MIS[M - 1][J - 1])
        )
    }
}
