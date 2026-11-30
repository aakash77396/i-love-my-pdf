public class PdfConverter implements IMessageConvert {
    
    public String convert(String file){
        return "<pdf> " + file + " </pdf>";
    }
}
