# MoneyMate release rules
# Room entities / DAOs are handled by Room's consumer rules.
# Keep Kotlin metadata for reflection-free enums used in preferences.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
# Keep line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
