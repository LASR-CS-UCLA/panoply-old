package panoply.sphere;

public class RegisteredListener {

    protected SphereEventListener sel;
    protected SphereHandle sh;

    public RegisteredListener(SphereHandle handle, SphereEventListener listener) {
	sh = handle;
	sel = listener;
    
    }

    public void triggerListener(Sphere s, SphereEvent e) {
	sel.eventReceived(s, sh, e);
    }
}
