# NewPipeExtractor обращается к этим классам по имени
-keep class org.schabi.newpipe.extractor.services.youtube.protos.** { *; }
-keep class org.schabi.newpipe.extractor.timeago.patterns.** { *; }

# Rhino исполняет скрипты YouTube и находит свои классы через отражение
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.ClassFileWriter
-dontwarn org.mozilla.javascript.**

# Журнал хранит ошибки: имена классов и номера строк нужны, чтобы понять, где сбой
-dontobfuscate
-keepattributes SourceFile,LineNumberTable
