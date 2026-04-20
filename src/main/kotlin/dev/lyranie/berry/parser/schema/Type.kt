/*
 * Copyright (c) 2026 lyranie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package dev.lyranie.berry.parser.schema

@Suppress("UNUSED")
open class Type(val byte: Byte) {
    class Reference(val name: String) : Type(0x4)
    class List(val name: String) : Type(0x5)

    companion object {
        val STRING = Type(0x1)
        val NUMBER = Type(0x2)
        val BOOLEAN = Type(0x3)
    }
}
