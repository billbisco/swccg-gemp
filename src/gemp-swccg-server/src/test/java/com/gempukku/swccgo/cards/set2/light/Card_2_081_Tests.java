package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cannon", "2_81");
                    put("ywing", "1_147");
                    put("bwing", "7_140");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("battery", "1_323");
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
    public void SW4IonCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cannon").getBlueprint();

        assertEquals("SW-4 Ion Cannon", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ION_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void SW4IonCannonDeploysForOneForceOnYourYwingOrBwingOnly() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var ywing = scn.GetLSCard("ywing");
        var bwing = scn.GetLSCard("bwing");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, ywing, bwing, xwing);
        scn.MoveCardsToLSHand(cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(cannon);
        assertTrue(scn.LSHasCardChoicesAvailable(ywing, bwing));
        assertTrue(scn.LSHasCardChoiceNotAvailable(xwing));
        scn.LSChooseCard(ywing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ywing, cannon));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario FiredAtStarDestroyer(int destiny) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var destroyer = scn.GetDSCard("destroyer");
        var cannon = scn.GetLSCard("cannon");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("ywing"), destroyer);
        scn.AttachCardsTo(scn.GetLSCard("ywing"), cannon);
        scn.AttachCardsTo(destroyer, scn.GetDSCard("battery"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(yavin);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void SW4IonCannonIonizesStarshipIfDestinyExceedsDefenseValue() {
        //test1: weapons on target lost; test2: armor and hyperspeed 0
        var scn = FiredAtStarDestroyer(7);
        var destroyer = scn.GetDSCard("destroyer");
        var battery = scn.GetDSCard("battery");
        assertInZone(Zone.LOST_PILE, battery); //test1
        assertEquals(0, scn.GetArmor(destroyer)); //test2
        assertEquals(0, scn.GetHyperspeed(destroyer)); //test2
        assertFalse(destroyer.isHit());
    }

    @Test
    public void SW4IonCannonDoesNothingIfDestinyDoesNotExceedDefenseValue() {
        var scn = FiredAtStarDestroyer(6);
        var destroyer = scn.GetDSCard("destroyer");
        var battery = scn.GetDSCard("battery");
        assertTrue(scn.IsAttachedTo(destroyer, battery));
        assertEquals(6, scn.GetArmor(destroyer));
        assertEquals(3, scn.GetHyperspeed(destroyer));
    }
}
