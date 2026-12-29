package pt.filtro.spam

import android.telecom.Call
import android.telecom.CallScreeningService

class CallFilter : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        val response = CallResponse.Builder()
        if (details.callDirection == Call.Details.DIRECTION_INCOMING) {
            val rules = Rules(this)
            val number = details.handle?.schemeSpecificPart
            val block = if (number.isNullOrBlank()) rules.blockHidden
                        else rules.isBlockedNumber(number)
            if (block) {
                response.setDisallowCall(true).setRejectCall(true)
                    .setSkipNotification(true)
            } else {
                val failed = android.os.Build.VERSION.SDK_INT >= 30 &&
                    details.callerNumberVerificationStatus ==
                    android.telecom.Connection.VERIFICATION_STATUS_FAILED
                val foreign = number != null && (number.startsWith("+") || number.startsWith("00")) &&
                    !number.startsWith("+351") && !number.startsWith("00351")
                if (failed || foreign || number.isNullOrBlank()) {
                    Guard.alert(this, number.hashCode(), "Cuidado com esta chamada",
                        if (failed) "O número pode ser falsificado."
                        else if (foreign) "Número estrangeiro que pode não ser de confiança."
                        else "Número oculto.")
                }
            }
        }
        respondToCall(details, response.build())
    }
}
