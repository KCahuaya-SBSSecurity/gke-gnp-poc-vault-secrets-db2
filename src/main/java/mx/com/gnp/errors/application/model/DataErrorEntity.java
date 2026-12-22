package mx.com.gnp.errors.application.model;
 
import lombok.Data;
import lombok.EqualsAndHashCode;
 
@Data
@EqualsAndHashCode(callSuper = true)
public class DataErrorEntity extends ErrorEntity {
    private Object details;
}