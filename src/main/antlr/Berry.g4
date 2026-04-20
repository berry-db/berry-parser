grammar Berry;

schema
    : database EOF
    ;

database
    : DATABASE LANGLE IDENTIFIER RANGLE LBRACE table+ RBRACE
    ;

table
    : TABLE LANGLE IDENTIFIER RANGLE LBRACE field+ RBRACE
    ;

field
    : IDENTIFIER COLON type parameters?
    ;

type
    : primitiveType
    | IDENTIFIER ELLIPSIS
    | IDENTIFIER
    ;

primitiveType
    : STRING
    | NUMBER
    | BOOLEAN
    ;

parameters
    : LBRACKET IDENTIFIER (COMMA IDENTIFIER)* RBRACKET
    ;

DATABASE : 'database' ;
TABLE    : 'table'    ;
STRING   : 'string'   ;
NUMBER   : 'number'   ;
BOOLEAN  : 'boolean'  ;

LANGLE   : '<'   ;
RANGLE   : '>'   ;
LBRACE   : '{'   ;
RBRACE   : '}'   ;
LBRACKET : '['   ;
RBRACKET : ']'   ;
LPAREN   : '('   ;
RPAREN   : ')'   ;
COLON    : ':'   ;
COMMA    : ','   ;
ELLIPSIS : '...' ;

IDENTIFIER : [a-zA-Z_][a-zA-Z0-9_]* ;

WS      : [ \t\r\n]+    -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;