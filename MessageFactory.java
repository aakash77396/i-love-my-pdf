public class MessageFactory {

    public static IMessageConvert getObj(String type){
        IMessageConvert convertObj;

        if(type.equalsIgnoreCase("pdf")){
            convertObj = new PdfConverter();
        }else if(type.equalsIgnoreCase("word")){
            convertObj = new WordConverter();
        }else{
            convertObj = null;
        }

        return convertObj;
    }
}
