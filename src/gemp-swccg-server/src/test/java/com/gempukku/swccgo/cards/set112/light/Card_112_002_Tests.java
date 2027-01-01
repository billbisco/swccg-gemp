package com.gempukku.swccgo.cards.set112.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jabba's Palace: Antechamber */
public class Card_112_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "112_2"); // Jabba's Palace: Antechamber
                    put("corellian", "2_6"); // Corellian
                    put("luke", "1_19"); // Luke Skywalker
                    put("scurrier", "7_52"); // Scurrier
                }},
                new HashMap<>() {{
                    put("rockWart", "7_213"); // Rock Wart
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JabbasPalaceAntechamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jabba's Palace: Antechamber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
    }

    @Test
    public void JabbasPalaceAntechamberHasTheseForceIcons() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
    }

    /** Rock Wart or Scurrier is with an opponent's trooper at this site until the end of its owner's battle phase; is the trooper eaten? */
    private boolean TrooperIsEaten(boolean atAntechamber, boolean darkCreature) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        var site = atAntechamber ? scn.GetLSCard("card") : scn.GetDSStartingLocation();
        var creature = darkCreature ? scn.GetDSCard("rockWart") : scn.GetLSCard("scurrier");
        var trooper = darkCreature ? scn.GetLSFiller(1) : scn.GetDSFiller(1);
        scn.MoveCardsToLocation(site, creature, trooper);
        if (darkCreature)
            scn.SkipToDSTurn(Phase.MOVE);
        else
            scn.SkipToLSTurn(Phase.MOVE);
        return trooper.getZone() != Zone.AT_LOCATION;
    }

    @Test
    public void JabbasPalaceAntechamberCreaturesCannotAttackHere() {
        assertTrue(TrooperIsEaten(false, true));
        assertFalse(TrooperIsEaten(true, true));
        assertTrue(TrooperIsEaten(false, false));
        assertFalse(TrooperIsEaten(true, false));
    }

    @Test
    public void JabbasPalaceAntechamberDarkSideForceDrainIsMinusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        assertEquals(2 - 1, scn.GetForceDrainTotal());
    }

    @Test
    public void JabbasPalaceAntechamberLightSideForceDrainIsNotReduced() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    /** Corellian (power 1), with Luke (power 3) or without a Rebel, battles Vader (power 6) here. */
    private VirtualTableScenario GetBattleScenario(boolean rebelPresent) {
        var scn = GetScenario();
        var site = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("corellian"), scn.GetDSCard("vader"));
        if (rebelPresent)
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void JabbasPalaceAntechamberYourTotalPowerIsPlusTwoOnlyWhileNoRebelsPresent() {
        var alone = GetBattleScenario(false);
        assertEquals(1 + 2, alone.GetLSTotalPower());
        assertEquals(6, alone.GetDSTotalPower());
        var withLuke = GetBattleScenario(true);
        assertEquals(1 + 3, withLuke.GetLSTotalPower());
        assertEquals(6, withLuke.GetDSTotalPower());
    }
}
