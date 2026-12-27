// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Demo;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "en-rUS-w390dp-h840dp-port-xhdpi", shadows = {Demo.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class EnglishGuideTest {
    @After
    public void restore() {
        new FormMatrix().restore();
    }
    @Test
    public void connections() throws Exception {
        var r = new ConnectionTest();
        r.init();
        assertEquals("Tried nothing", NightPost.nothing);
        r.receiver(2, Demo.receiver);
        r.receiver(2, "org.example.watch");
        var c = new ConnectionMatrix();
        var s = new ServiceTest();
        for (int[] wh : new int[][] {{390, 840}, {840, 400}}) {
            c.test("en", wh[0], wh[1], 1f, true);
            s.test("en", wh[0], wh[1], 1f, true);
        }
        assertEquals(4, c.count);
        System.out.println("English service captures with English status text");
    }
}
