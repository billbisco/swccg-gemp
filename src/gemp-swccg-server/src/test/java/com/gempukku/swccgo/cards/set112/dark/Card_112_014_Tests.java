package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_112_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("blaster2", "1_152");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("jabba", "112_14");
                    put("chall", "106_11");
                    put("greedo", "2_89");
                    put("palace", "6_171");
                    put("jundland", "1_293");
                    put("tarkin", "1_179");
                }},
                20, 20,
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
    public void MightyJabbaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jabba").getBlueprint();

        assertEquals("Mighty Jabba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.HUTT, card.getSpecies());
        assertTrue(card.hasPersona(Persona.JABBA));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.GANGSTER);
        }});
    }

    private VirtualTableScenario jabbaInHandDuringDeploy() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("jabba"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("palace"));
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void MightyJabbaDeploysMinusTwoToJabbasPalaceSite() {
        var scn = jabbaInHandDuringDeploy();
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("jabba"), scn.GetDSCard("palace"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void MightyJabbaDeploysForFullCostElsewhere() {
        var scn = jabbaInHandDuringDeploy();
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("jabba"), scn.GetDSStartingLocation());
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    private int battleDestiniesWith(String companion) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"), scn.GetDSCard(companion), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void MightyJabbaAddsOneBattleDestinyWithYourAlienLeaderOnly() {
        assertEquals(2, battleDestiniesWith("chall"));
        //alien who is not a leader; leader who is not an alien
        assertEquals(1, battleDestiniesWith("greedo"));
        assertEquals(1, battleDestiniesWith("tarkin"));
    }

    @Test
    public void MightyJabbaMayEscortACaptiveThoughNotAWarrior() {
        var scn = GetScenario();
        var querying = scn.game().getModifiersQuerying();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), luke);
        assertFalse(scn.GetDSCard("jabba").getBlueprint().hasIcon(Icon.WARRIOR));
        assertTrue(querying.canEscortCaptive(scn.gameState(), scn.GetDSCard("jabba"), luke, false));
    }

    @Test
    public void MightyJabbaUsesTwoForceToMoveUsingLandspeed() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");
        var greedo = scn.GetDSCard("greedo");
        var jundland = scn.GetDSCard("jundland");
        scn.StartGame();
        scn.MoveLocationToTable(jundland);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba, greedo);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.PassBattleActions();
        scn.DSMoveCard(greedo, jundland);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSMoveCard(jabba, jundland);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertAtLocation(jundland, jabba, greedo);
    }

    private VirtualTableScenario lukeWithBlasterAgainstJabbaAnd(String... companions) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        for (var companion : companions) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(companion));
        }
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster2"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void MightyJabbaMayBeTargetedByWeaponsWithoutYourOtherAliensPresent() {
        var scn = lukeWithBlasterAgainstJabbaAnd("tarkin");
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("jabba"), scn.GetDSCard("tarkin")));
    }

    @Test
    public void MightyJabbaMayNotBeTargetedByWeaponsUntilYourOtherAliensPresentAreHit() {
        var scn = lukeWithBlasterAgainstJabbaAnd("greedo", "tarkin");
        var jabba = scn.GetDSCard("jabba");
        var greedo = scn.GetDSCard("greedo");
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        assertTrue(scn.LSHasCardChoiceAvailable(greedo));
        assertTrue(scn.LSHasCardChoiceNotAvailable(jabba));
        scn.LSChooseCard(greedo);
        scn.PrepareLSDestiny(6);
        scn.PassAllResponses();
        assertTrue(greedo.isHit());

        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster2"));
        assertTrue(scn.LSHasCardChoiceAvailable(jabba));
    }

    @Test
    public void MightyJabbaIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("jabba")), scn.epsilon);
    }
}
