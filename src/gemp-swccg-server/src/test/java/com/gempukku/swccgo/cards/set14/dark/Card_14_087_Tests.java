package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Rune Haako, Legal Counsel */
public class Card_14_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_28"); // Rebel Trooper
                    put("han", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("runeHaakoLegalCounsel", "14_87");
                    put("throne", "12_174"); // Theed Palace Throne Room
                    put("courtyard", "12_172"); // Theed Palace Courtyard
                    put("plains", "12_170"); // Battle Plains
                    put("bd1", "12_118"); // Security Battle Droid
                    put("bd2", "12_118"); // Security Battle Droid
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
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
    public void RuneHaakoLegalCounselStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("runeHaakoLegalCounsel").getBlueprint();
        
        assertEquals("Rune Haako, Legal Counsel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAAKO);
        }});
    }

    @Test
    public void RuneHaakoLegalCounselPowerAndDefenseValuePlusTwoWithABattleDroid() {
        var scn = GetScenario();
        //test1: alone
        //test2: droid at another site
        //test3: two droids add 2 only
        var runeHaakoLegalCounsel = scn.GetDSCard("runeHaakoLegalCounsel");
        var bd1 = scn.GetDSCard("bd1");
        var bd2 = scn.GetDSCard("bd2");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, runeHaakoLegalCounsel);
        scn.MoveCardsToLocation(lstart, bd1);
        assertEquals(2, scn.GetPower(runeHaakoLegalCounsel)); //test2
        assertEquals(3, scn.GetDefense(runeHaakoLegalCounsel));
        scn.MoveCardsToLocation(dstart, bd1);
        assertEquals(2 + 2, scn.GetPower(runeHaakoLegalCounsel));
        assertEquals(3 + 2, scn.GetDefense(runeHaakoLegalCounsel));
        scn.MoveCardsToLocation(dstart, bd2);
        assertEquals(2 + 2, scn.GetPower(runeHaakoLegalCounsel)); //test3
    }

    /** Dark Side battles with Motti and a stormtrooper and draws a battle destiny of 2; returns the attrition against Light Side. */
    private int GetAttrition(boolean haakoAtThroneRoom, String battleSite, String... droids) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var runeHaakoLegalCounsel = scn.GetDSCard("runeHaakoLegalCounsel");
        var throne = scn.GetDSCard("throne");
        var courtyard = scn.GetDSCard("courtyard");
        var motti = scn.GetDSCard("motti");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(courtyard);
        scn.MoveCardsToLocation(haakoAtThroneRoom ? throne : courtyard, runeHaakoLegalCounsel);
        var site = battleSite.equals("market") ? scn.GetDSStartingLocation() : scn.GetDSCard(battleSite);
        scn.MoveCardsToLocation(site, motti, storm, luke, han);
        for (String droid : droids) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(droid));
        }
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(2);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void RuneHaakoLegalCounselAtThroneRoomAddsNumberOfBattleDroidsPresentToAttritionAtNabooSites() {
        var scn = GetScenario();
        //test1: related site
        //test2: same site
        //test3: only droids at the battle site count
        assertEquals(2 + 2, GetAttrition(true, "courtyard", "bd1", "bd2")); //test1
        assertEquals(2 + 1, GetAttrition(true, "courtyard", "bd1"));
        assertEquals(2 + 1, GetAttrition(true, "throne", "bd1")); //test2
        assertEquals(2, GetAttrition(true, "courtyard")); //test3
    }

    @Test
    public void RuneHaakoLegalCounselDoesNotAddToAttritionElsewhere() {
        var scn = GetScenario();
        //test1: Haako not at the Throne Room
        //test2: battle not on Naboo
        assertEquals(2, GetAttrition(false, "throne", "bd1")); //test1
        assertEquals(2, GetAttrition(true, "market", "bd1")); //test2
    }
}
