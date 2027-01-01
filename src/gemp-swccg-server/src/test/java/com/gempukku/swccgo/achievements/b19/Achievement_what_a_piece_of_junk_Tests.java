package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * What A Piece Of Junk! (what-a-piece-of-junk), Plays group, 3 points, Generic.
 * Catalog wording: "You play or deploy cards of 7 different card types in one game."
 * <p>
 * Each player deploys a location, a starship, a character, a weapon, a device and an Effect and plays an Interrupt
 * (see CardTypesTable). Starting locations and other cards put on the table before the recorder is attached do not
 * count. A second card of a type already counted adds nothing.
 */
public class Achievement_what_a_piece_of_junk_Tests {
    private static final String ID = "what-a-piece-of-junk";

    @Test
    public void WhatAPieceOfJunkCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("What A Piece Of Junk!", row.name());
        assertEquals("You play or deploy cards of 7 different card types in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SevenCardTypesEarnItForDarkOnly() {
        var scn = CardTypesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CardTypesTable.darkDeployPhaseWith(scn, "tatooine", "tie", "trooper", "blaster", "comlink", "rack", "ommni");

        CardTypesTable.darkLocation(scn);
        CardTypesTable.darkStarship(scn);
        CardTypesTable.darkCharacter(scn, "trooper");
        CardTypesTable.darkOnTrooper(scn, "blaster");
        CardTypesTable.darkOnTrooper(scn, "comlink");
        CardTypesTable.darkEffect(scn);
        awards.AssertNotEarned(scn.DS, ID);
        CardTypesTable.darkInterrupt(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("7", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SevenCardTypesEarnItForLightOnly() {
        var scn = CardTypesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CardTypesTable.lightDeployPhaseWith(scn, "tatooine", "xwing", "rebel", "blaster", "bino", "klorslug", "bith");

        CardTypesTable.lightLocation(scn);
        CardTypesTable.lightStarship(scn);
        CardTypesTable.lightCharacter(scn);
        CardTypesTable.lightOnRebel(scn, "blaster");
        CardTypesTable.lightOnRebel(scn, "bino");
        CardTypesTable.lightEffect(scn);
        CardTypesTable.lightInterrupt(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SixCardTypesAndARepeatDoNotEarnIt() {
        var scn = CardTypesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CardTypesTable.darkDeployPhaseWith(scn, "trooper", "trooper2", "blaster", "comlink", "rack", "ommni", "tatooine");

        CardTypesTable.darkLocation(scn);
        CardTypesTable.darkCharacter(scn, "trooper");
        // A second character is a seventh card but still the sixth type.
        CardTypesTable.darkCharacter(scn, "trooper2");
        CardTypesTable.darkOnTrooper(scn, "blaster");
        CardTypesTable.darkOnTrooper(scn, "comlink");
        CardTypesTable.darkEffect(scn);
        CardTypesTable.darkInterrupt(scn);

        awards.AssertNobodyEarned(ID);
    }
}
