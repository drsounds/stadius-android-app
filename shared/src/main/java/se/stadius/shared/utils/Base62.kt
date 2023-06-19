package se.stadius.shared.utils

/**
 * Code based on https://stackoverflow.com/questions/1119722/base-62-conversion
 */

//val BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"

/**
 * Decode a Base X encoded string into the number
 * Arguments:
 * - `string`: The encoded string
 * - `alphabet`: The alphabet to use for decoding
 **/
// fun base62Decode(str: String, alphabet : String = BASE62) : Double {
// val base = alphabet.length.toDouble()
// val strlen = str.length.toDouble()
// var num = 0.0
//
// var idx = 0.0
// for (char in str) {
// val power = (strlen - (idx + 1f))
// num += alphabet.indexOf(char) * Math.pow(base, power)
// idx += 1
// }
// return num
// }
//
// /**
// * Encode a positive number into Base X and return the string.
//
// Arguments:
// - `num`: The number to encode
// - `alphabet`: The alphabet to use for encoding
// */
// fun base2Encode(num : String, alphabet : String = BASE62) {
//
// if (num == 0) {
// return alphabet[0]
// }
// var arr : MutableList<String> = mutableListOf()
// var base = alphabet.length.toDouble()
// while (num > 0) {
// num, rem = num.rem(base)
// arr_append(alphabet[rem])
// }
// arr.reverse()
// }