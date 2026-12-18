package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Coruscant: Galactic Senate (12_167) with Coruscant senators (Coruscant set). Light: Tendau Bendon (12_32), Yarua
 * (12_34), Liana Merian (12_11), Horox Ryyder (12_8), Senator Palpatine (12_29, politics 4). Dark: Aks Moe (12_97),
 * Tikkes (12_122), Lott Dod (12_110, politics 4), Toonbuck Toora (12_123), Orn Free Taa (12_113). Vote Now! (12_71
 * Light, 12_162 Dark): "During your control phase, draw destiny. If destiny &gt; 2, draw up to X cards (maximum 4)
 * from Reserve Deck, where X = your total politics at Galactic Senate minus opponent's total politics at Galactic
 * Senate."
 */
final class SenateTable {
    static final String[] LIGHT_SENATORS = {"tendau", "yarua", "liana", "horox", "palpatine"};
    static final String[] DARK_SENATORS = {"aksMoe", "tikkes", "lottDod", "toonbuck", "ornFreeTaa"};

    private SenateTable() {
    }

    static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("tendau", "12_32");
                    put("yarua", "12_34");
                    put("liana", "12_11");
                    put("horox", "12_8");
                    put("palpatine", "12_29");
                    put("voteNow", "12_71");
                }},
                new HashMap<>() {{
                    put("senate", "12_167");
                    put("aksMoe", "12_97");
                    put("tikkes", "12_122");
                    put("lottDod", "12_110");
                    put("toonbuck", "12_123");
                    put("ornFreeTaa", "12_113");
                    put("voteNow", "12_162");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        return scn;
    }

    static PhysicalCardImpl senate(VirtualTableScenario scn) {
        return scn.GetDSCard("senate");
    }

    /** Light deploys {@code senator} from hand to Galactic Senate in its first deploy phase. */
    static void lightDeploysToTheSenate(VirtualTableScenario scn, PhysicalCardImpl senator) {
        scn.MoveCardsToLSHand(senator);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        scn.LSDeployCard(senator);
        scn.LSChooseCard(senate(scn));
        scn.PassAllResponses();
        assertEquals(senate(scn), senator.getAtLocation());
    }

    /** Dark deploys {@code senator} from hand to Galactic Senate in its first deploy phase. */
    static void darkDeploysToTheSenate(VirtualTableScenario scn, PhysicalCardImpl senator) {
        scn.MoveCardsToDSHand(senator);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(senator);
        scn.DSChooseCard(senate(scn));
        scn.PassAllResponses();
        assertEquals(senate(scn), senator.getAtLocation());
    }
}
