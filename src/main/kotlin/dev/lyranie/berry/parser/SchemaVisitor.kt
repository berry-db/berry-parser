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

import BerryBaseVisitor
import BerryParser
import dev.lyranie.berry.parser.exception.UnsupportedParameterException
import dev.lyranie.berry.parser.exception.UnsupportedTypeException
import dev.lyranie.berry.parser.schema.Field
import dev.lyranie.berry.parser.schema.Parameter
import dev.lyranie.berry.parser.schema.Schema
import dev.lyranie.berry.parser.schema.Table
import dev.lyranie.berry.parser.schema.Type

object SchemaVisitor : BerryBaseVisitor<Any>() {
    override fun visitSchema(ctx: BerryParser.SchemaContext): Schema = visitDatabase(ctx.database())

    override fun visitDatabase(ctx: BerryParser.DatabaseContext): Schema {
        val name = ctx.IDENTIFIER().text
        val tables = ctx.table().map(this::visitTable)

        return Schema(name, tables)
    }

    override fun visitTable(ctx: BerryParser.TableContext): Table {
        val name = ctx.IDENTIFIER().text
        val fields = ctx.field().map(this::visitField)

        return Table(name, fields)
    }

    override fun visitField(ctx: BerryParser.FieldContext): Field {
        val name = ctx.IDENTIFIER().text
        val type = visitType(ctx.type())
        val parameters = ctx.parameters()?.IDENTIFIER()?.map {
            when (it.text) {
                "primary" -> Parameter.Primary
                "unique" -> Parameter.Unique
                else -> throw UnsupportedParameterException(it.text)
            }
        } ?: emptyList()

        return Field(name, type, parameters)
    }

    override fun visitType(ctx: BerryParser.TypeContext): Type {
        ctx.primitiveType()?.let { return visitPrimitiveType(ctx.primitiveType()) }

        val name = ctx.IDENTIFIER().text
        ctx.ELLIPSIS()?.let {
            return Type.List(name)
        }

        return Type.Reference(name)
    }

    override fun visitPrimitiveType(ctx: BerryParser.PrimitiveTypeContext): Type = when {
        ctx.STRING() != null -> Type.STRING
        ctx.NUMBER() != null -> Type.NUMBER
        ctx.BOOLEAN() != null -> Type.BOOLEAN
        else -> throw UnsupportedTypeException(ctx.text)
    }
}
