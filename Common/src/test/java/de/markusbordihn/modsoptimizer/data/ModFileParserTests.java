/*
 * Copyright 2022 Markus Bordihn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package de.markusbordihn.modsoptimizer.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.markusbordihn.modsoptimizer.data.ModFileData.ModType;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ModFileParserTests {

  @Test
  @DisplayName("Parse standard ISO 8601 timestamp correctly")
  void testStandardTimestamp() {
    assertEquals(
        LocalDateTime.of(2024, 12, 8, 3, 10, 9),
        ModFileParser.parseTimestamp("2024-12-08T03:10:09+0000"));
  }

  @Test
  @DisplayName("Parse non-standard timestamp format correctly")
  void testNoneStandardTimestamp() {
    assertEquals(
        LocalDateTime.of(2024, 12, 8, 0, 19, 01),
        ModFileParser.parseTimestamp("2024-12-08-00:19:01"));
  }

  @Test
  @DisplayName("Parse timestamp with nanoseconds correctly")
  void testNanoTimestamp() {
    LocalDateTime result = ModFileParser.parseTimestamp("2024-12-08T03:10:09.753051715");
    assertEquals(2024, result.getYear());
    assertEquals(753051715, result.getNano());
  }

  @Test
  @DisplayName("Parse zoned timestamp with nanoseconds correctly")
  void testNanoZonedTimestamp() {
    assertEquals(
        LocalDateTime.of(2024, 12, 8, 3, 10, 9, 753051715),
        ModFileParser.parseTimestamp("2024-12-08T03:10:09.753051715Z"));
  }

  @Test
  @DisplayName("Return empty timestamp for invalid input")
  void testInvalidTimestamp() {
    assertEquals(ModFileData.EMPTY_TIMESTAMP, ModFileParser.parseTimestamp("invalid"));
  }

  @Test
  @DisplayName("Return empty timestamp for null input")
  void testNullTimestamp() {
    assertEquals(ModFileData.EMPTY_TIMESTAMP, ModFileParser.parseTimestamp(null));
  }

  @Test
  @DisplayName("Detect NeoForge mod from filename")
  void testNeoForgeModType() {
    assertEquals(
        ModType.NEOFORGE, ModFileParser.getModTypeByFileName("example-mod-neoforge-1.0.0.jar"));
    assertEquals(ModType.NEOFORGE, ModFileParser.getModTypeByFileName("example-mod-neoforge.jar"));
  }

  @Test
  @DisplayName("Detect Fabric mod from filename")
  void testFabricModType() {
    assertEquals(
        ModType.FABRIC, ModFileParser.getModTypeByFileName("example-mod-fabric-1.0.0.jar"));
    assertEquals(ModType.FABRIC, ModFileParser.getModTypeByFileName("example-mod-fabric.jar"));
  }

  @Test
  @DisplayName("Detect Forge mod from filename")
  void testForgeModType() {
    assertEquals(ModType.FORGE, ModFileParser.getModTypeByFileName("example-mod-forge-1.0.0.jar"));
    assertEquals(ModType.FORGE, ModFileParser.getModTypeByFileName("example-mod-forge.jar"));
  }

  @Test
  @DisplayName("Detect Quilt mod from filename")
  void testQuiltModType() {
    assertEquals(ModType.QUILT, ModFileParser.getModTypeByFileName("example-mod-quilt-1.0.0.jar"));
    assertEquals(ModType.QUILT, ModFileParser.getModTypeByFileName("example-mod-quilt.jar"));
  }

  @Test
  @DisplayName("Return null for filename without mod type indicators")
  void testUnknownModType() {
    assertEquals(ModType.UNKNOWN,ModFileParser.getModTypeByFileName("example-mod-1.0.0.jar"));
  }

  @Test
  @DisplayName("Return null for non-JAR files")
  void testNonJarFile() {
    assertEquals(ModType.UNKNOWN, ModFileParser.getModTypeByFileName("example-mod-forge-1.0.0.zip"));
  }

  @Test
  @DisplayName("Handle case-insensitive filename detection")
  void testCaseInsensitiveDetection() {
    assertEquals(
        ModType.FORGE, ModFileParser.getModTypeByFileName("EXAMPLE-MOD-FORGE-1.0.0.JAR"));
    assertEquals(
        ModType.FABRIC, ModFileParser.getModTypeByFileName("Example-Mod-Fabric.Jar"));
  }

  @Test
  @DisplayName("Handle filename with path separators")
  void testFilenameWithPath() {
    assertEquals(
        ModType.NEOFORGE,
        ModFileParser.getModTypeByFileName("C:\\mods\\example-mod-neoforge-1.0.0.jar"));
    assertEquals(
        ModType.FABRIC,
        ModFileParser.getModTypeByFileName("/home/user/mods/example-mod-fabric.jar"));
  }
}
