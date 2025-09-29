
זתרגיל JAVA: 
2. הסבר טיפול במקרי קצה בחילוק:
באופן רגיל (double/float) חלוקה ב-0 נותנת Infinity או NaN
והחישוב ממשיך מה שמסוכן לחישוב התוצאה.
לעומת זאת אם משתמשים באוביקט מסוג BigDecimal בחלוקה ב-0 הוא יזרוק שגיאה
מה שמגן עלינו מטעויות בחישוב ומיידע אותנו שקרתה שגיאה
ולכן חייבים לבדוק את המכנה לפני החלוקה או לטפל בשגיאה
דוגמת קוד לחלוקה באפס ללא BigDecimal:
    System.out.println(10.0/0.0); // Infinity
    System.out.println(0.0/0.0);  // NaN
דוגמא ל BigDecimal שזורק שגיאה:
try { System.out.println(new BigDecimal("10").divide(BigDecimal.ZERO)); }
    catch (ArithmeticException e) { System.out.println(e.getMessage()); } 
מכנה 0 מחזיר 0 עם :BigDecimal
static BigDecimal safeDiv(BigDecimal n, BigDecimal d,int scale){
    return (d==null||d.compareTo(BigDecimal.ZERO)==0)
      ? BigDecimal.ZERO.setScale(scale,RoundingMode.HALF_UP)
      : n.divide(d,scale,RoundingMode.HALF_UP);
בדוגמא הזו אם התוצאה היא שבר אינסופי,
אז בלי scale זה זורק חריגה:
try { System.out.println(new BigDecimal("10").divide(new BigDecimal("3"))); }
    catch (ArithmeticException e) { System.out.println("need scale"); }
    System.out.println(new BigDecimal("10").divide(new BigDecimal("3"),2,RoundingMode.HALF_UP));//3.33
5.
אם היינו מגדירים את customerID כint
כאשר היתה מגיעה חשבונית ללא לקוח המזהה היה 0
מה שיכול להיות מזהה לקוח בפני עצמו
והיינו צריכים להגדיר מזהה ספציפי לחשבונית ללא לקוח
כמו כן כשמשתמשים בטיפוסים גנריים כמו map הערכים חייבים להיות
רק טיפוסי רפרנס וכן Integer מונע שגיאה בזמן unboxing
כמו כן לא נשתמש ב== עם Integer אלא רק עם equals
לפני intValue/compareTo  עלInteger  לבדוק null אחרת הקריאה תיפול
***
הקריאה paidAmount.compareTo(amount) < 0 תעבור קומפילציה אך תיפול בזמן ריצה.
היא תזרוק שגיאה NullPointerException בגלל שניסו להפעיל מתודה על Null.
לא יודפס ערך, כפלט נקבל  StackTrace של NPE מהשורה הזו.
התיקון:
boolean notFullyPaid = (paidAmount == null ? BigDecimal.ZERO : paidAmount)
        .compareTo(amount == null ? BigDecimal.ZERO : amount) < 0;

