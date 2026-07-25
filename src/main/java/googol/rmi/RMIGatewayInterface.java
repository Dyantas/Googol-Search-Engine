package googol.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import googol.model.PageInfo;

// Interface remota para o Gateway
public interface RMIGatewayInterface extends Remote {
    void indexUrl(String url) throws RemoteException;
    ArrayList<PageInfo> search(String query, int page) throws RemoteException;
    ArrayList<String> getBacklinks(String url) throws RemoteException;
    Map<String, PageInfo> getPages() throws RemoteException;
}