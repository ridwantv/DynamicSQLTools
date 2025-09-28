package id.ridwan.tools.generator;

import jakarta.persistence.Entity;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.tools.*;
import java.io.*;
import java.util.*;

@SupportedAnnotationTypes("jakarta.persistence.Entity")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public class QueryDslGenerator extends AbstractProcessor {

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (Element e : roundEnv.getElementsAnnotatedWith(Entity.class)) {
            if (e.getKind() != ElementKind.CLASS) continue;
            TypeElement type = (TypeElement) e;
            String entityName = type.getSimpleName().toString();
            String pkg = processingEnv.getElementUtils().getPackageOf(e).getQualifiedName().toString();

            List<String> fields = new ArrayList<>();
            for (Element f : type.getEnclosedElements()) {
                if (f.getKind() == ElementKind.FIELD) {
                    fields.add(f.getSimpleName().toString());
                }
            }

            try {
                generateQueryClass(pkg, entityName);
                generateSelectClass(pkg, entityName, fields);
                generateWhereClass(pkg, entityName, fields);
                generateOrderByClass(pkg, entityName, fields);
                generateInsertClass(pkg, entityName, fields);
                generateUpdateClass(pkg, entityName, fields);
                generateDeleteClass(pkg, entityName);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
        return true;
    }

    private void generateQueryClass(String pkg, String entity) throws IOException {
        String className = entity + "Query";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import id.ridwan.tools.sql.AbstractQuery;\n");
            w.write("\npublic class " + className + " extends AbstractQuery<" + className + "> {\n");
            w.write("    public " + className + "() { super(" + entity + ".class); }\n");
            w.write("    public " + entity + "Select select() { return new " + entity + "Select(this, alias, select); }\n");
            w.write("    public " + entity + "Where where() { if (where.length()==0) where.append(\" WHERE \"); return new " + entity + "Where(this, alias, where, params); }\n");
            w.write("    public " + entity + "OrderBy orderBy() { if (orderBy.length()==0) orderBy.append(\" ORDER BY \"); return new " + entity + "OrderBy(this, alias, orderBy); }\n");
            w.write("}\n");
        }
    }

    private void generateSelectClass(String pkg, String entity, List<String> fields) throws IOException {
        String className = entity + "Select";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import id.ridwan.tools.sql.SelectBuilder;\n");
            w.write("\npublic class " + className + " extends SelectBuilder {\n");
            for (String field : fields) {
                w.write("    public " + className + " " + field + "() { column(\"" + field + "\"); return this; }\n");
            }
            w.write("    public " + entity + "Query done() { return (" + entity + "Query) parent; }\n");
            w.write("    public " + className + "(" + entity + "Query parent, String alias, StringBuilder target) { super(parent, alias, target); }\n");
            w.write("}\n");
        }
    }

    private void generateWhereClass(String pkg, String entity, List<String> fields) throws IOException {
        String className = entity + "Where";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import java.util.List;\n");
            w.write("import id.ridwan.tools.sql.WhereBuilder;\n");
            w.write("\npublic class " + className + " extends WhereBuilder {\n");
            for (String field : fields) {
                w.write("    public " + className + " " + field + "() { column(\"" + field + "\"); return this; }\n");
            }
            w.write("    public " + entity + "Query done() { return (" + entity + "Query) parent; }\n");
            w.write("    public " + className + "(" + entity + "Query parent, String alias, StringBuilder target, List<Object> params) { super(parent, alias, target, params); }\n");
            w.write("}\n");
        }
    }

    private void generateOrderByClass(String pkg, String entity, List<String> fields) throws IOException {
        String className = entity + "OrderBy";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import id.ridwan.tools.sql.OrderByBuilder;\n");
            w.write("\npublic class " + className + " extends OrderByBuilder {\n");
            for (String field : fields) {
                w.write("    public " + className + " " + field + "() { column(\"" + field + "\"); return this; }\n");
            }
            w.write("    public " + entity + "Query done() { return (" + entity + "Query) parent; }\n");
            w.write("    public " + className + "(" + entity + "Query parent, String alias, StringBuilder target) { super(parent, alias, target); }\n");
            w.write("}\n");
        }
    }

    private void generateInsertClass(String pkg, String entity, List<String> fields) throws IOException {
        String className = entity + "Insert";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import id.ridwan.tools.sql.InsertBuilder;\n");
            w.write("\npublic class " + className + " extends InsertBuilder {\n");
            for (String field : fields) {
                w.write("    public " + className + " " + field + "(Object value) { addValue(\"" + field + "\", value); return this; }\n");
            }
            w.write("}\n");
        }
    }

    private void generateUpdateClass(String pkg, String entity, List<String> fields) throws IOException {
        String className = entity + "Update";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import id.ridwan.tools.sql.UpdateBuilder;\n");
            w.write("\npublic class " + className + " extends UpdateBuilder {\n");
            for (String field : fields) {
                w.write("    public " + className + " " + field + "(Object value) { set(\"" + field + "\", value); return this; }\n");
            }
            w.write("}\n");
        }
    }

    private void generateDeleteClass(String pkg, String entity) throws IOException {
        String className = entity + "Delete";
        JavaFileObject file = processingEnv.getFiler().createSourceFile(pkg + "." + className);
        try (Writer w = file.openWriter()) {
            w.write("package " + pkg + ";\n\n");
            w.write("import id.ridwan.tools.sql.DeleteBuilder;\n");
            w.write("\npublic class " + className + " extends DeleteBuilder {\n");
            w.write("    public " + className + "() { super(\"" + entity.toLowerCase() + "\"); }\n");
            w.write("}\n");
        }
    }
}
