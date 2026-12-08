/**
 * exteption writes message when API is sends error
 */
public class DataProviderException extends RuntimeException{
    public DataProviderException(String message) {super(message);}

    public DataProviderException(String message, Throwable cause) {super(message, cause);}
}
