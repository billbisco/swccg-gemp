package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** We Don't Have Time For This */
public class Card_14_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_45"); // We Don't Have Time For This
                    put("amidala", "14_25"); // Queen Amidala
                    put("panaka", "12_2"); // Captain Panaka
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard
                }},
                new HashMap<>() {{
                    put("droid1", "14_73"); // Battle Droid Officer
                    put("droid2", "14_73"); // Battle Droid Officer
                    put("mechanic", "1_186"); // LIN-V8M (Elleyein-Veeateemm)
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeDontHaveTimeForThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("We Don't Have Time For This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** These characters battle Vader at Marketplace. */
    private VirtualTableScenario GetBattleScenario(boolean amidalaThere, boolean panakaThere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(amidalaThere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("amidala"));
        scn.MoveCardsToLocation(panakaThere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("panaka"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void WeDontHaveTimeForThisAddsTwoBattleDestinyWithAmidalaAndPanakaInBattleTogether() {
        var scn = GetBattleScenario(true, true);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void WeDontHaveTimeForThisAddsNoBattleDestinyUnlessBothAreInTheBattle() {
        var amidalaOnly = GetBattleScenario(true, false);
        assertFalse(amidalaOnly.LSCardPlayAvailable(amidalaOnly.GetLSCard("card")));
        var panakaOnly = GetBattleScenario(false, true);
        assertFalse(panakaOnly.LSCardPlayAvailable(panakaOnly.GetLSCard("card")));
    }

    /** These characters are at an interior or an exterior Naboo site. */
    private VirtualTableScenario GetSiteScenario(boolean interiorNaboo, String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveLocationToTable(scn.GetLSCard("courtyard"));
        for (var character : characters)
            scn.MoveCardsToLocation(scn.GetLSCard(interiorNaboo ? "hallway" : "courtyard"), scn.GetDSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WeDontHaveTimeForThisOneBattleDroidOfOpponentsChoiceIsLostWhenDestinyIsGreater() {
        var scn = GetSiteScenario(true, "droid1", "droid2", "tarkin", "mechanic");
        scn.PrepareLSDestiny(3); // 3 > 2
        scn.LSPlayCard(scn.GetLSCard("card"), "Target battle droids");
        scn.LSChooseCard(scn.GetLSCard("hallway"));
        scn.PassAllResponses();
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tarkin")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("mechanic")));
        scn.DSChooseCard(scn.GetDSCard("droid2"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("droid2"), scn.GetLSCard("card"));
        assertAtLocation(scn.GetLSCard("hallway"), scn.GetDSCard("droid1"), scn.GetDSCard("tarkin"), scn.GetDSCard("mechanic"));
    }

    @Test
    public void WeDontHaveTimeForThisFailsWhenDestinyEqualsNumberOfBattleDroids() {
        var scn = GetSiteScenario(true, "droid1", "droid2", "tarkin");
        scn.PrepareLSDestiny(2); // 2 = 2
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("hallway"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("hallway"), scn.GetDSCard("droid1"), scn.GetDSCard("droid2"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void WeDontHaveTimeForThisFailsWhenTheDestinyDrawFails() {
        var scn = GetSiteScenario(true, "droid1");
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("hallway"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("hallway"), scn.GetDSCard("droid1"));
    }

    @Test
    public void WeDontHaveTimeForThisRequiresABattleDroidAtAnInteriorNabooSite() {
        var exterior = GetSiteScenario(false, "droid1");
        assertFalse(exterior.LSCardPlayAvailable(exterior.GetLSCard("card")));
        var noBattleDroid = GetSiteScenario(true, "tarkin", "mechanic");
        assertFalse(noBattleDroid.LSCardPlayAvailable(noBattleDroid.GetLSCard("card")));
    }
}
