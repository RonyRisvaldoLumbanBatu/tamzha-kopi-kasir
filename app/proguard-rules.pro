# Tambahkan aturan ProGuard khusus project di sini.
# Apache POI butuh beberapa pengecualian bila minify diaktifkan:
-dontwarn org.apache.poi.**
-dontwarn org.openxmlformats.**
-dontwarn org.apache.xmlbeans.**
-dontwarn com.microsoft.schemas.**
-dontwarn javax.xml.**
