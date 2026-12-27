package org.thakhin.keyboard;
import java.math.BigDecimal;
import java.math.MathContext;

/** Bounded arithmetic parser, no scripting or evaluation of executable text. */
final class ToolMath {
 private final String s; private int p; private static final MathContext MC=MathContext.DECIMAL64;
 private ToolMath(String s){this.s=s.replace("×","*").replace("÷","/").replace("−","-").replaceAll("\\s+","");}
 static String calculate(String expression) {
  if(expression==null||expression.length()>120)throw new IllegalArgumentException("Expression too long");
  ToolMath m=new ToolMath(expression);BigDecimal v=m.expr();if(m.p!=m.s.length())throw new IllegalArgumentException("Invalid expression");
  return v.stripTrailingZeros().toPlainString();
 }
 private boolean eat(char c){if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
 private BigDecimal expr(){BigDecimal v=term();while(true){if(eat('+'))v=v.add(term(),MC);else if(eat('-'))v=v.subtract(term(),MC);else return v;}}
 private BigDecimal term(){BigDecimal v=factor();while(true){if(eat('*'))v=v.multiply(factor(),MC);else if(eat('/'))v=v.divide(factor(),MC);else return v;}}
 private BigDecimal factor(){if(eat('+'))return factor();if(eat('-'))return factor().negate(MC);BigDecimal v;if(eat('(')){v=expr();if(!eat(')'))throw new IllegalArgumentException("Missing )");}else{int start=p;while(p<s.length()&&("0123456789.".indexOf(s.charAt(p))>=0))p++;if(start==p)throw new IllegalArgumentException("Number required");v=new BigDecimal(s.substring(start,p),MC);}while(eat('%'))v=v.divide(BigDecimal.valueOf(100),MC);return v;}
}
