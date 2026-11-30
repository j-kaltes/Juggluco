package tk.glucodata.glucosecomplication

import android.content.ComponentName
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.NoDataComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import tk.glucodata.Applic
import tk.glucodata.Log
import tk.glucodata.Natives
import tk.glucodata.Notify
import tk.glucodata.R

/**
 * Provides the glucose value as a NUMERIC complication (RANGED_VALUE), so watch faces
 * (e.g. Watch Face Format) can read it as a number, e.g. [COMPLICATION.RANGED_VALUE_VALUE],
 * in addition to the text (also set, so it is available as [COMPLICATION.TEXT]).
 * The number is in the unit chosen in Juggluco (mg/dL or mmol/L).
 */
class GlucoseRangedComplicationService : SuspendingComplicationDataSourceService() {

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        if (request.complicationType != ComplicationType.RANGED_VALUE) {
            return null
        }
        return getGlucose(false)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        if (type != ComplicationType.RANGED_VALUE) return null
        return getGlucose(true)
    }

    companion object {
        private const val LOG_ID = "GlucoseRangedComplicationService"

        // Gauge range, only used for the ranged part of the data. The value is clamped to it.
        private const val MIN_MGDL = 40f
        private const val MAX_MGDL = 400f
        private const val MIN_MMOL = 2.2f
        private const val MAX_MMOL = 22.2f

        private val complicationDataSourceUpdateRequester =
            ComplicationDataSourceUpdateRequester.create(
                context = Applic.app,
                complicationDataSourceComponent = ComponentName(
                    Applic.app,
                    GlucoseRangedComplicationService::class.java
                )
            )

        fun update() {
            complicationDataSourceUpdateRequester.requestUpdateAll()
        }

        private fun getGlucose(preview: Boolean): ComplicationData {
            val mmol = Applic.unit == 1
            val min = if (mmol) MIN_MMOL else MIN_MGDL
            val max = if (mmol) MAX_MMOL else MAX_MGDL
            val now = System.currentTimeMillis()
            val glucose = Natives.lastglucose()

            val text: String
            val number: Float
            if (glucose != null && (now - glucose.time * 1000L) < Notify.glucosetimeout) {
                text = glucose.value
                // Some locales use a decimal comma.
                number = glucose.value.replace(',', '.').toFloatOrNull()
                    ?: return NoDataComplicationData()
            } else if (preview) {
                text = if (mmol) "5.6" else "101"
                number = text.toFloat()
            } else {
                Log.i(LOG_ID, "no recent glucose")
                return NoDataComplicationData()
            }

            val contentDescription = PlainComplicationText.Builder(
                Applic.app.getString(R.string.glucoserangedcomplicationlabel)
            ).build()

            return RangedValueComplicationData.Builder(
                value = number.coerceIn(min, max),
                min = min,
                max = max,
                contentDescription = contentDescription
            )
                .setText(PlainComplicationText.Builder(text).build())
                .setTapAction(if (preview) null else Notify.mkpendingall(Applic.app, 1002))
                .build()
        }
    }
}
