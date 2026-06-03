package database;

public class DBOperations {
    
    public void selectOperation(String id){
        DBOSelect dbo = new DBOperationsImpl();
        dbo.selectOperation(id);
    }
    
    public void insertOperation(String id, String name, String course){
        DBOInsert dbo = new DBOperationsImpl();
        dbo.insertOperation(id,name,course);
    }
    
    public void updateOperation(String id, String name, String course){
        DBOUpdate dbo = new DBOperationsImpl();
        dbo.updateOperation(id,name,course);
    }
    
    public void deleteOperation(String id){
        DBODelete dbo = new DBOperationsImpl();
        dbo.deleteOperation(id);
    }
}