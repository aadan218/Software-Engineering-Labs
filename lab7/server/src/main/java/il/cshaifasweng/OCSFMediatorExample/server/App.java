package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

/**
 * Starts the tic-tac-toe server.
 * Usage: java -jar server.jar [port]   (default port 3000)
 */
public class App
{

	private static SimpleServer server;
    public static void main( String[] args ) throws IOException
    {
        int port = 3000;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Bad port '" + args[0] + "', using 3000");
            }
        }
        server = new SimpleServer(port);
        printAddresses();
        server.listen();
    }

    // prints the IPs of this computer so the second computer knows where to connect
    private static void printAddresses() {
        System.out.println("Clients can connect to one of these addresses:");
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                for (InetAddress address : Collections.list(ni.getInetAddresses())) {
                    if (address instanceof Inet4Address) {
                        System.out.println("  " + address.getHostAddress() + "  (" + ni.getDisplayName() + ")");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("  (could not read network interfaces)");
        }
        System.out.println("  localhost  (same computer)");
    }
}
