package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("gailid", "6_104");
                    put("mosep", "2_97");
                    put("chamber", "6_162");
                    put("trooper", "1_194");
                    put("skiff", "6_173");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
                    put("workshop", "6_163");
                    put("eisley", "1_295");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GailidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gailid").getBlueprint();

        assertEquals("Gailid", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
            add(Keyword.TAX_COLLECTOR);
        }});
    }

    @Test
    public void GailidDeploysFreeToSameSiteAsMosep() {
        var scn = GetScenario();
        var gailid = scn.GetDSCard("gailid");
        var mosep = scn.GetDSCard("mosep");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        //test1: free; test2: not to other sites
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mosep);
        scn.MoveCardsToDSHand(gailid);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetDSForcePileCount());
        scn.DSDeployCard(gailid);
        assertTrue(scn.DSHasCardChoiceNotAvailable(lsSite)); //test2
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, gailid);
        assertEquals(1, scn.GetDSForcePileCount()); //test1
    }

    private int DrainAt(String site, boolean gailidAtAudienceChamber) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveLocationToTable(scn.GetDSCard("workshop"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(gailidAtAudienceChamber ? scn.GetDSCard("chamber") : scn.GetDSStartingLocation(), scn.GetDSCard("gailid"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard(site));
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void GailidAddsOneToYourForceDrainsAtJabbasPalaceSitesWhileAtAudienceChamber() {
        //test1: Jabba's Palace site; test2: another site; test3: Gailid elsewhere
        assertEquals(DrainAt("workshop", false) + 1, DrainAt("workshop", true)); //test1
        assertEquals(DrainAt("eisley", false), DrainAt("eisley", true)); //test2
    }

    @Test
    public void GailidAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var gailid = scn.GetDSCard("gailid");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        //test1: piloting; test2: driving a transport vehicle is not piloting
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPilot(destroyer, gailid);
        assertEquals(8 + 2, scn.GetPower(destroyer)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("skiff"));
        scn.BoardAsPilot(scn.GetDSCard("skiff"), scn.GetDSCard("gailid"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("skiff"))); //test2
    }
}
