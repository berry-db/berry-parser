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

package dev.lyranie.berry.parser

import BerryLexer
import BerryParser
import dev.lyranie.berry.parser.schema.Schema
import org.antlr.v4.runtime.BailErrorStrategy
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import java.io.File

@Suppress("TooGenericExceptionThrown")
object SchemaParser {
    fun parse(file: File): Schema {
        if (!file.exists()) {
            throw RuntimeException("Cannot find schema.bdbs file, aborting")
        }

        val content = file.readText(Charsets.UTF_8)
        val charStream = CharStreams.fromString(content)
        val lexer = BerryLexer(charStream)
        val tokenStream = CommonTokenStream(lexer)
        val parser = BerryParser(tokenStream)

        parser.errorHandler = BailErrorStrategy()

        val schema = SchemaVisitor.visitSchema(parser.schema())

        val errors = SchemaValidator.validate(schema)
        if (errors.isNotEmpty()) {
            throw IllegalStateException(
                "Schema validation failed:\n" + errors.joinToString("\n") {
                    "  - ${it.message}"
                }
            )
        }

        return schema
    }
}
