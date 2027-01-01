package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Planet Defender Ion Cannon */
public class Card_3_078_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_78");
                    put("xwing", "1_146");
                    put("bay", "3_59");
                    put("corridor", "3_58");
                    put("power", "3_8");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("hoth", "3_143");
                    put("battery", "1_323");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PlanetDefenderIonCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Planet Defender Ion Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ION_CANNON);
        }});
    }

    @Test
    public void PlanetDefenderIonCannonDeploysOnlyOnExteriorRebelBaseSiteForFourForce() {
        //not on the interior Echo Corridor, not on a site that is no Rebel Base
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("corridor"), scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("bay"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetLSCard("card")));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    /** The cannon at Echo Docking Bay, powered by EG-4, fires at a Star Destroyer (armor 6) with a Turbolaser Battery aboard, in a battle at Hoth, with this destiny. */
    private VirtualTableScenario GetShot(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("power"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSCard("hoth"));
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.LSChooseCard(scn.GetDSCard("destroyer"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void PlanetDefenderIonCannonRemovesWeaponsPowerAndHyperspeedOfCapitalStarshipWhenDestinyPlusThreeExceedsArmor() {
        var scn = GetShot(4);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("battery")));
        assertEquals(0, scn.GetPower(scn.GetDSCard("destroyer")));
        assertEquals(0, scn.GetHyperspeed(scn.GetDSCard("destroyer")));
        scn = GetShot(3);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery")));
        assertEquals(3, scn.GetHyperspeed(scn.GetDSCard("destroyer")));
    }
}
