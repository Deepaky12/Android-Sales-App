# Keep Groovy-related classes
-keep class groovy.lang.** { *; }
-keepclassmembers class groovy.lang.** { *; }

# Keep Logback's GafferConfigurator class
-keep class ch.qos.logback.classic.gaffer.GafferConfigurator { *; }

# Suppress warnings for classes used in libraries
# Keep rules to prevent the removal of required classes
-dontwarn com.thoughtworks.xstream.XStream
-dontwarn com.thoughtworks.xstream.io.HierarchicalStreamDriver
-dontwarn com.thoughtworks.xstream.io.xml.StaxDriver
-dontwarn java.beans.BeanInfo
-dontwarn java.beans.EventSetDescriptor
-dontwarn java.beans.Introspector
-dontwarn java.beans.PropertyDescriptor
-dontwarn java.lang.invoke.SwitchPoint
-dontwarn javax.annotation.concurrent.GuardedBy
-dontwarn javax.annotation.concurrent.Immutable
-dontwarn javax.annotation.concurrent.NotThreadSafe
-dontwarn javax.annotation.concurrent.ThreadSafe
-dontwarn javax.script.ScriptEngineFactory
-dontwarn org.apache.ivy.Ivy
-dontwarn org.apache.ivy.core.IvyContext
-dontwarn org.apache.ivy.core.report.ArtifactDownloadReport
-dontwarn org.apache.ivy.core.report.ResolveReport
-dontwarn org.apache.ivy.core.settings.IvySettings
-dontwarn org.apache.ivy.plugins.resolver.ChainResolver
-dontwarn org.apache.ivy.plugins.resolver.DependencyResolver
-dontwarn org.apache.ivy.plugins.resolver.IBiblioResolver
-dontwarn org.apache.ivy.plugins.resolver.ResolverSettings
-dontwarn org.apache.ivy.util.DefaultMessageLogger
-dontwarn org.apache.ivy.util.Message
-dontwarn org.apiguardian.api.API$Status
-dontwarn org.apiguardian.api.API
-dontwarn org.fusesource.hawtjni.runtime.ArgFlag
-dontwarn org.fusesource.hawtjni.runtime.ClassFlag
-dontwarn org.fusesource.hawtjni.runtime.FieldFlag
-dontwarn org.fusesource.hawtjni.runtime.JniArg
-dontwarn org.fusesource.hawtjni.runtime.JniClass
-dontwarn org.fusesource.hawtjni.runtime.JniField
-dontwarn org.fusesource.hawtjni.runtime.JniMethod
-dontwarn org.fusesource.hawtjni.runtime.MethodFlag

# Suppress warnings for AWT classes (Apache POI dependencies)
-dontwarn java.awt.Color
-dontwarn org.apache.poi.hssf.util.HSSFColor
-dontwarn org.apache.poi.ss.usermodel.Color
-dontwarn java.awt.color.ColorSpace
-dontwarn java.awt.geom.AffineTransform
-dontwarn java.awt.geom.Dimension2D
-dontwarn java.awt.geom.Path2D
-dontwarn java.awt.geom.PathIterator
-dontwarn java.awt.geom.Point2D
-dontwarn java.awt.geom.Rectangle2D$Double
-dontwarn java.awt.geom.Rectangle2D
-dontwarn java.awt.image.BufferedImage


# Uncomment this to preserve the line number information for debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to hide the original source file name.
-renamesourcefileattribute SourceFile
