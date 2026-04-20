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

import dev.lyranie.berry.parser.error.SchemaValidationError
import dev.lyranie.berry.parser.schema.Field
import dev.lyranie.berry.parser.schema.Parameter
import dev.lyranie.berry.parser.schema.Schema
import dev.lyranie.berry.parser.schema.Table
import dev.lyranie.berry.parser.schema.Type

object SchemaValidator {
    fun validate(schema: Schema): List<SchemaValidationError> {
        val errors = arrayListOf<SchemaValidationError>()
        val tables = arrayListOf<String>()

        schema.tables.forEach {
            if (!tables.add(it.name)) {
                errors.add(SchemaValidationError("Duplicate table name: '${it.name}'"))
            }
        }

        schema.tables.forEach {
            errors.addAll(validateTable(it, tables))
        }

        return errors
    }

    private fun validateTable(table: Table, tables: List<String>): List<SchemaValidationError> {
        val errors = arrayListOf<SchemaValidationError>()
        val fields = arrayListOf<String>()

        table.fields.forEach {
            if (!fields.add(it.name)) {
                errors.add(SchemaValidationError("Duplicate field name: '${it.name}'"))
            }

            errors.addAll(validateField(it, tables))
        }

        val primaryFields = table.fields.flatMap { field -> field.parameters.map { it == Parameter.Primary } }.size

        if (primaryFields > 1) {
            errors.add(SchemaValidationError("A table can only have 1 primary field"))
        }

        if (primaryFields == 0) {
            errors.add(SchemaValidationError("A table requires a primary field"))
        }

        return errors
    }

    private fun validateField(field: Field, tables: List<String>): List<SchemaValidationError> {
        val errors = arrayListOf<SchemaValidationError>()

        when (field.type) {
            is Type.Reference -> {
                if (field.type.name !in tables) {
                    errors.add(SchemaValidationError("Unable to find type '${field.type.name}'"))
                }
            }

            is Type.List -> {
                if (field.type.name !in tables) {
                    errors.add(SchemaValidationError("Unable to find type '${field.type.name}'"))
                }
            }
        }

        field.parameters.forEach {
            if (it.name!in listOf("primary", "unique")) {
                errors.add(SchemaValidationError("Invalid parameter '$it'"))
            }
        }

        return errors
    }
}
