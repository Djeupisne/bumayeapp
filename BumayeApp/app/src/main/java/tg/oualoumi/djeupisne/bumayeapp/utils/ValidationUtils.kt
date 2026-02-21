package tg.oualoumi.djeupisne.bumayeapp.utils

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

object Validator {


    private const val DATE_PATTERN = "dd/MM/yyyy"
    private val PHONE_NUMBER_REGEX = Regex("^[0-9]{8,12}\$")
    private val NUMERIC_REGEX = Regex("^[0-9]+(\\.[0-9]+)?\$")


    fun isPhoneValid(phone: String): Boolean {
        val cleanPhone = phone.replace(Regex("[^0-9]"), "")
        return cleanPhone.matches(PHONE_NUMBER_REGEX)
    }


    fun isDateValid(dateStr: String): Boolean {
        if (dateStr.isBlank()) return false

        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date = sdf.parse(dateStr)
            date != null && !dateStr.contains("NaN")
        } catch (e: ParseException) {
            false
        } catch (e: IllegalArgumentException) {
            false
        }
    }


    fun isDateEqualOrAfter(dateStr1: String, dateStr2: String): Boolean {
        if (!isDateValid(dateStr1) || !isDateValid(dateStr2)) {
            return false
        }

        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date1 = sdf.parse(dateStr1)
            val date2 = sdf.parse(dateStr2)

            date1 != null && date2 != null && !date1.before(date2)
        } catch (e: Exception) {
            false
        }
    }


    fun isDateAfter(dateStr1: String, dateStr2: String): Boolean {
        if (!isDateValid(dateStr1) || !isDateValid(dateStr2)) {
            return false
        }

        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date1 = sdf.parse(dateStr1)
            val date2 = sdf.parse(dateStr2)

            date1 != null && date2 != null && date1.after(date2)
        } catch (e: Exception) {
            false
        }
    }


    fun isNumeric(str: String): Boolean {
        if (str.isBlank()) return false
        return str.matches(NUMERIC_REGEX)
    }


    fun isInteger(str: String): Boolean {
        return try {
            str.toInt()
            true
        } catch (e: NumberFormatException) {
            false
        }
    }


    fun isDouble(str: String): Boolean {
        return try {
            str.toDouble()
            true
        } catch (e: NumberFormatException) {
            false
        }
    }


    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
        return sdf.format(Date())
    }


    fun getTomorrowDate(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
        return sdf.format(calendar.time)
    }


    fun addDaysToDate(dateStr: String, days: Int): String {
        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date = sdf.parse(dateStr)

            if (date != null) {
                val calendar = Calendar.getInstance()
                calendar.time = date
                calendar.add(Calendar.DAY_OF_MONTH, days)
                sdf.format(calendar.time)
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }


    fun getDaysDifference(dateStr1: String, dateStr2: String): Int {
        if (!isDateValid(dateStr1) || !isDateValid(dateStr2)) {
            return 0
        }

        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date1 = sdf.parse(dateStr1)
            val date2 = sdf.parse(dateStr2)

            if (date1 != null && date2 != null) {
                val diff = date1.time - date2.time
                (diff / (1000 * 60 * 60 * 24)).toInt()
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }


    fun isFutureDate(dateStr: String): Boolean {
        if (!isDateValid(dateStr)) return false

        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date = sdf.parse(dateStr)
            val today = sdf.parse(getCurrentDate())

            date != null && today != null && date.after(today)
        } catch (e: Exception) {
            false
        }
    }


    fun isPastDate(dateStr: String): Boolean {
        if (!isDateValid(dateStr)) return false

        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
            sdf.isLenient = false
            val date = sdf.parse(dateStr)
            val today = sdf.parse(getCurrentDate())

            date != null && today != null && date.before(today)
        } catch (e: Exception) {
            false
        }
    }


    fun formatNumber(number: Double): String {
        return try {
            val formatter = java.text.NumberFormat.getInstance(Locale.FRANCE)
            formatter.format(number)
        } catch (e: Exception) {
            number.toString()
        }
    }


    fun formatCurrency(amount: Double): String {
        return "${formatNumber(amount)} FCFA"
    }


    fun isValidName(name: String): Boolean {
        if (name.isBlank()) return false
        val nameRegex = Regex("^[A-Za-zÀ-ÿ'\\-\\s]{2,50}\$")
        return name.matches(nameRegex)
    }


    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
        return email.matches(emailRegex)
    }


    fun isPositiveAmount(amount: Double): Boolean {
        return amount >= 0
    }


    fun isStrictlyPositiveAmount(amount: Double): Boolean {
        return amount > 0
    }


    fun calculateAdvancePercentage(total: Double, advance: Double): Int {
        return if (total > 0) {
            ((advance / total) * 100).toInt()
        } else {
            0
        }
    }

    fun isNotEmpty(str: String): Boolean {
        return str.trim().isNotEmpty()
    }


    fun isValidLength(str: String, minLength: Int, maxLength: Int): Boolean {
        return str.length in minLength..maxLength
    }
}